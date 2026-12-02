package com.ollieapps.collegeplanner.Activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.SystemBarStyle;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.ollieapps.collegeplanner.Activities.Fragments.Home.HomeFragment;
import com.ollieapps.collegeplanner.Activities.Fragments.Homework.HomeworkFragment;
import com.ollieapps.collegeplanner.Activities.Fragments.NavigationDrawerFragment;
import com.ollieapps.collegeplanner.Activities.Fragments.Timetable.TimetableTableFragment;
import com.ollieapps.collegeplanner.Backend.BackupManager;
import com.ollieapps.collegeplanner.Backend.TimetableDataSource;
import com.ollieapps.collegeplanner.R;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import org.json.JSONException;

public class MainActivity extends AppCompatActivity implements NavigationDrawerFragment.NavigationDrawerCallbacks {
    public static final String FLAGS = "FLAGS";
    public static final String NOTFIRSTRUN = "FIRSTRUN";
    private static final String STATE_TITLE = "STATE_TITLE";
    private static final String STATE_SECTION = "STATE_SECTION";

    private NavigationDrawerFragment mNavigationDrawerFragment;
    private CharSequence mTitle;
    private int currentSection = 1;
    private OnBackPressedCallback drawerBackCallback;

    private final ActivityResultLauncher<String> exportBackupLauncher =
            registerForActivityResult(new ActivityResultContracts.CreateDocument("application/json"), uri -> {
                if (uri != null) {
                    writeBackupToUri(uri);
                }
            });

    private final ActivityResultLauncher<String[]> importBackupLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    confirmAndRestoreBackup(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(
                this,
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT));
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        View contentContainer = findViewById(R.id.container);
        ViewCompat.setOnApplyWindowInsetsListener(toolbar, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(insets.left, insets.top, insets.right, 0);
            return windowInsets;
        });
        ViewCompat.setOnApplyWindowInsetsListener(contentContainer, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(insets.left, 0, insets.right, insets.bottom);
            return windowInsets;
        });

        SharedPreferences sp = getSharedPreferences(FLAGS, MODE_PRIVATE);
        if (!sp.getBoolean(NOTFIRSTRUN, false)) {
            TimetableDataSource tds = new TimetableDataSource(this);
            tds.open();
            tds.ensureInitialized();
            tds.close();
            sp.edit().putBoolean(NOTFIRSTRUN, true).apply();
        }

        if (savedInstanceState != null) {
            this.mTitle = savedInstanceState.getCharSequence(STATE_TITLE, getString(R.string.title_section1));
            this.currentSection = savedInstanceState.getInt(STATE_SECTION, 1);
        } else {
            this.mTitle = getString(R.string.title_section1);
        }

        this.mNavigationDrawerFragment = (NavigationDrawerFragment) getSupportFragmentManager()
                .findFragmentById(R.id.navigation_drawer);

        this.drawerBackCallback = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                if (mNavigationDrawerFragment != null && mNavigationDrawerFragment.isDrawerOpen()) {
                    mNavigationDrawerFragment.closeDrawer();
                }
            }
        };
        getOnBackPressedDispatcher().addCallback(this, this.drawerBackCallback);

        DrawerLayout drawerLayout = findViewById(R.id.drawer_layout);
        if (this.mNavigationDrawerFragment != null) {
            this.mNavigationDrawerFragment.setUp(
                    R.id.navigation_drawer,
                    drawerLayout,
                    toolbar,
                    new DrawerLayout.SimpleDrawerListener() {
                        @Override
                        public void onDrawerOpened(View drawerView) {
                            drawerBackCallback.setEnabled(true);
                        }

                        @Override
                        public void onDrawerClosed(View drawerView) {
                            drawerBackCallback.setEnabled(false);
                        }
                    });
            this.drawerBackCallback.setEnabled(this.mNavigationDrawerFragment.isDrawerOpen());
        }

        restoreActionBar();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putCharSequence(STATE_TITLE, this.mTitle);
        outState.putInt(STATE_SECTION, this.currentSection);
    }

    @Override
    public void onNavigationDrawerItemSelected(int position) {
        Fragment fragment;
        switch (position) {
            case 1:
                fragment = new HomeworkFragment();
                this.currentSection = 2;
                this.mTitle = getString(R.string.title_section2);
                break;
            case 2:
                fragment = new TimetableTableFragment();
                this.currentSection = 3;
                this.mTitle = getString(R.string.title_section3);
                break;
            case 0:
            default:
                fragment = new HomeFragment();
                this.currentSection = 1;
                this.mTitle = getString(R.string.title_section1);
                break;
        }
        FragmentManager fragmentManager = getSupportFragmentManager();
        fragmentManager.beginTransaction().replace(R.id.container, fragment).commit();
        restoreActionBar();
        invalidateOptionsMenu();
    }

    public void onSectionAttached(int number) {
        this.currentSection = number;
        switch (number) {
            case 1:
                this.mTitle = getString(R.string.title_section1);
                break;
            case 2:
                this.mTitle = getString(R.string.title_section2);
                break;
            case 3:
                this.mTitle = getString(R.string.title_section3);
                break;
            default:
                break;
        }
        restoreActionBar();
    }

    public void restoreActionBar() {
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayShowTitleEnabled(true);
            actionBar.setTitle(this.mTitle);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (this.mNavigationDrawerFragment != null && this.mNavigationDrawerFragment.isDrawerOpen()) {
            getMenuInflater().inflate(R.menu.global, menu);
            ActionBar actionBar = getSupportActionBar();
            if (actionBar != null) {
                actionBar.setTitle(R.string.app_name);
            }
            return true;
        }
        if (this.currentSection == 1) {
            getMenuInflater().inflate(R.menu.main, menu);
        } else if (this.currentSection == 2) {
            getMenuInflater().inflate(R.menu.homework, menu);
        } else if (this.currentSection == 3) {
            getMenuInflater().inflate(R.menu.timetable, menu);
        } else {
            getMenuInflater().inflate(R.menu.global, menu);
        }
        getMenuInflater().inflate(R.menu.backup, menu);
        restoreActionBar();
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_homework_add) {
            startActivity(new Intent(this, HomeworkAddActivity.class));
            return true;
        }
        if (id == R.id.action_lesson_add) {
            startActivity(new Intent(this, LessonAddActivity.class));
            return true;
        }
        if (id == R.id.action_backup_export) {
            this.exportBackupLauncher.launch("college-planner-backup.json");
            return true;
        }
        if (id == R.id.action_backup_import) {
            this.importBackupLauncher.launch(new String[]{"application/json", "text/plain", "*/*"});
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void writeBackupToUri(Uri uri) {
        try {
            String json = BackupManager.exportToJson(this);
            try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                if (out == null) {
                    throw new IOException("Could not open output stream");
                }
                out.write(json.getBytes(StandardCharsets.UTF_8));
            }
            Toast.makeText(this, R.string.backup_export_success, Toast.LENGTH_SHORT).show();
        } catch (IOException | JSONException e) {
            Toast.makeText(this, R.string.backup_export_failed, Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmAndRestoreBackup(Uri uri) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.backup_import_confirm_title)
                .setMessage(R.string.backup_import_confirm_message)
                .setPositiveButton(R.string.ok, (dialog, which) -> restoreBackupFromUri(uri))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void restoreBackupFromUri(Uri uri) {
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            if (in == null) {
                throw new IOException("Could not open input stream");
            }
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append('\n');
                }
            }
            BackupManager.importFromJson(this, sb.toString());
            onNavigationDrawerItemSelected(this.currentSection - 1);
            Toast.makeText(this, R.string.backup_import_success, Toast.LENGTH_SHORT).show();
        } catch (IOException | JSONException e) {
            Toast.makeText(this, R.string.backup_import_failed, Toast.LENGTH_SHORT).show();
        }
    }

    public void onClickHomeHomeworkTitle(View v) {
        if (this.mNavigationDrawerFragment != null) {
            this.mNavigationDrawerFragment.selectItem(1);
        } else {
            onNavigationDrawerItemSelected(1);
        }
    }

    public void onClickHomeTimetableTitle(View v) {
        if (this.mNavigationDrawerFragment != null) {
            this.mNavigationDrawerFragment.selectItem(2);
        } else {
            onNavigationDrawerItemSelected(2);
        }
    }
}
