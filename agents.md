# Agents Guide — College Planner

This file captures key architectural conventions, Google Play / Android 16 requirements, UI decisions, and environment learnings from reconstructing and modernizing **College Planner** (`com.ollieapps.collegeplanner2`).

## Project Overview & Identity
- **Package / Application ID**: `com.ollieapps.collegeplanner2` (`namespace` remains `com.ollieapps.collegeplanner` in `app/build.gradle.kts` to preserve decompiled source structure).
- **Display Name**: `College Planner` (`app/src/main/res/values/strings.xml`).
- **SDK & Build**: Gradle `8.11.1`, AGP `8.9.1`, Java 17 toolchain, `compileSdk = 36`, `targetSdk = 36` (Android 16), `minSdk = 24` (required by Google Play automatic protection).
- **History**: Reconstructed via `jadx` from the 2014 APK (`com.ollieapps.collegeplanner`, `versionCode 6`, `targetSdk 19`). Published under `com.ollieapps.collegeplanner2` because the legacy 2014 keystore was lost and the original listing was not enrolled in Play App Signing.

## Architecture & Data Persistence
- **100% Offline SQLite Storage**:
  - `HomeworkSQLiteHelper` (`homework.db`, version `2`) and `TimetableSQLiteHelper` (`timetable.db`, version `3`, table name `homework` preserved intentionally).
  - Always use parameterized SQLite queries (`?` selectionArgs) and try-with-resources for `Cursor`s.
  - `TimetableDataSource.ensureInitialized()` guarantees the 26 timetable slots exist without relying solely on a first-run `SharedPreferences` flag.
- **Fragments & State**:
  - Nested fragments (`HomeFragment`, `HomeworkFragment`, `TimetableTableFragment`, `TimetableListFragment`, `HomeworkHomeFragment`) must use `getChildFragmentManager()` (not parent `FragmentManager`) and guard initial transactions with `if (savedInstanceState == null)`.
  - List fragments reload fresh data from SQLite in `onResume()` rather than mutating global static lists.
- **Home Screen App Widget**:
  - `TimetableAppWidgetProvider` + `TimetableWidgetService` + `TimetableViewsFactory` (`onDataSetChanged()` reloads today's timetable).
  - `PendingIntent`s must use explicit component intents with `FLAG_IMMUTABLE` (or `FLAG_MUTABLE` for `setPendingIntentTemplate` row fill-in intents).
  - `RemoteViews.setRemoteAdapter(int, Intent)` and `notifyAppWidgetViewDataChanged` carry `@SuppressWarnings("deprecation")` in `TimetableAppWidgetProvider` for `minSdk 24` compatibility.

## Android 16 (API 36) & Google Play Compliance
- **Edge-to-Edge Mandatory**: All activities call `EdgeToEdge.enable(this, SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT), SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT))` and apply `WindowInsetsCompat` (`systemBars() | displayCutout() | ime()`) padding so dark system bar icons remain legible against the light toolbar and white background.
- **Predictive Back**: `android:enableOnBackInvokedCallback="true"` is enabled in `AndroidManifest.xml`, and `MainActivity` manages drawer back navigation via `OnBackPressedCallback` instead of deprecated `onBackPressed()`.
- **Large Screens & Resizability**: No `android:screenOrientation="portrait"` lock; form activities (`HomeworkAddActivity`, `LessonAddActivity`) are wrapped in `ScrollView`s.
- **Manifest & Backup**: All activities, receivers, and services declare explicit `android:exported`; `backup_rules.xml` and `data_extraction_rules.xml` scope backups to `homework.db`, `timetable.db`, and `sharedpref`.
- **Privacy Policy**: Hosted as Markdown in `PRIVACY_POLICY.md` at the repo root (GitHub Pages is not used; avoid creating `docs/` HTML duplicates unless Pages is enabled). The app requests zero network permissions, collects no data, and has no ads or analytics.

## UI & Asset Conventions
- Preserve the classic light Holo-inspired palette (`#F3F3F3` toolbar with `#CCCCCC` 1dp divider, `#33B5E5` timetable header, `#FFBB33` homework header, `#E0E0E0` 4dp-radius buttons, `#FFFFFF` adaptive icon background with `ic_launcher_nobackground.png`).
- After UI or visual asset changes (e.g., Play Store icons, feature graphics, or emulator screenshots), always visually inspect generated PNGs before finalizing.

## Signing, Git & Build Environment Learnings
- **Never commit binaries or secrets**: `.gitignore` excludes `*.apk`, `*.jks`, `*.keystore`, `*.pem`, `pepk.jar`, `output.zip`, and `keystore.properties`. Keep keystores and release `.aab` artifacts outside the repo (e.g. `Downloads/`).
- **Play App Signing**: Always enroll new apps in Play App Signing from initial release so a lost upload key can be reset without losing the package ID. Increment `versionCode` for every Play Console upload (`versionCode = 3` is the current bundle).
- **WSL2 / Sandboxed Environment Notes**:
  - Do not commit `gradle` / `android` caches into the repo; point `ANDROID_HOME`, `ANDROID_USER_HOME`, `GRADLE_USER_HOME`, and `JAVA_HOME` (JDK 21 with `javac`) to writable directories (e.g. `/tmp/...`) when running `./gradlew`.
  - Use `--no-daemon` for reliable single-shot Gradle runs (`./gradlew testDebugUnitTest assembleDebug bundleRelease lint --no-daemon`).
  - `origin` uses SSH (`git@github.com:ollie299792458/CollegePlanner.git`); if the user's SSH key is passphrase-protected, ask the user to run `git push` in an interactive terminal.
