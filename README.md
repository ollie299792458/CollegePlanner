# College Planner

> **About This Release**  
> **College Planner** (`com.ollieapps.collegeplanner2`, `versionCode 1`, `versionName 2.0.0`) succeeds the original 2014 release (`com.ollieapps.collegeplanner`, originally created as an A-Level Extended Project). Because the original 2014 signing keystore is no longer available and the legacy Play Store listing was not enrolled in Play App Signing, this repository was reconstructed from the original APK, modernized for **Android 16 (API 36)**, and prepared as a fresh Google Play listing under the updated package ID.

## Features
- **Home Dashboard**: Displays today's lessons alongside upcoming homework items.
- **Homework Tracker**: Add, edit, and delete assignments with due dates, subjects, and teachers (stored locally in SQLite).
- **Weekly Timetable**: 5×5 Monday–Friday, Periods 1–5 grid with subject, room, and teacher details.
- **Home Screen Widget**: Shows today's timetable with tap-to-refresh and tap-to-edit lesson support.

## Modernization Highlights (Android 16 / API 36)
- Rebuilt with Gradle `8.11.1`, Android Gradle Plugin `8.9.1`, Java 17, `compileSdk 36`, `targetSdk 36`, and `minSdk 23`.
- Migrated legacy `android.support.v4` / `v7` components to AndroidX (`AppCompatActivity`, `MaterialToolbar`, `DrawerLayout`, `FragmentContainerView`) and Material 3 while preserving the original light Holo-style UI (`#F3F3F3` toolbar, `#33B5E5` timetable headers, `#FFBB33` homework headers).
- Implemented mandatory Android 16 behaviors: light edge-to-edge system bars with `WindowInsetsCompat` padding and predictive back navigation (`OnBackPressedCallback` + `android:enableOnBackInvokedCallback="true"`).
- Updated manifest `android:exported` flags, backup/data extraction rules, `PendingIntent` mutability flags, adaptive launcher icon, and parameterized SQLite queries while preserving existing `homework.db` and `timetable.db` schemas.

## Building & Testing

```bash
# Build debug APK
./gradlew assembleDebug

# Run unit tests
./gradlew testDebugUnitTest

# Build release AAB (unsigned)
./gradlew bundleRelease
```

## Privacy Policy
See [PRIVACY_POLICY.md](PRIVACY_POLICY.md) or [docs/privacy-policy.html](docs/privacy-policy.html).

