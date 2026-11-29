package com.ollieapps.collegeplanner.Activities;

import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.android.material.appbar.MaterialToolbar;
import com.ollieapps.collegeplanner.Backend.TimetableDataSource;
import com.ollieapps.collegeplanner.Backend.TimetableItem;
import com.ollieapps.collegeplanner.R;
import com.ollieapps.collegeplanner.TimetableAppWidgetProvider;
import java.util.ArrayList;

public class LessonAddActivity extends AppCompatActivity {
    private Spinner daySpinner;
    private Spinner periodSpinner;
    private EditText subjectInput;
    private EditText teacherInput;
    private EditText roomInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(
                this,
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT));
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lesson_add);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        ViewCompat.setOnApplyWindowInsetsListener(toolbar, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(insets.left, insets.top, insets.right, 0);
            return windowInsets;
        });
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.lesson_add_root), (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(0, 0, 0, insets.bottom);
            return windowInsets;
        });

        this.daySpinner = findViewById(R.id.new_lesson_day);
        ArrayAdapter<CharSequence> adapterDays = ArrayAdapter.createFromResource(
                this, R.array.Days, android.R.layout.simple_spinner_item);
        adapterDays.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        this.daySpinner.setAdapter(adapterDays);

        this.periodSpinner = findViewById(R.id.new_lesson_period);
        ArrayAdapter<CharSequence> adapterPeriod = ArrayAdapter.createFromResource(
                this, R.array.periods, android.R.layout.simple_spinner_item);
        adapterPeriod.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        this.periodSpinner.setAdapter(adapterPeriod);

        this.subjectInput = findViewById(R.id.new_lesson_name);
        this.teacherInput = findViewById(R.id.lesson_add_teacher);
        this.roomInput = findViewById(R.id.lesson_add_room);

        Button saveButton = findViewById(R.id.new_lesson_add);
        saveButton.setOnClickListener(v -> saveLesson());

        Bundle extras = getIntent().getExtras();
        if (extras != null && extras.containsKey("EXTRA_POSITION")) {
            String value = extras.getString("EXTRA_POSITION");
            if (value != null) {
                try {
                    int position = Integer.parseInt(value);
                    if (position >= 0 && position < 25) {
                        this.periodSpinner.setSelection(position / 5);
                        this.daySpinner.setSelection(position % 5);

                        TimetableDataSource tds = new TimetableDataSource(this);
                        tds.open();
                        tds.ensureInitialized();
                        ArrayList<TimetableItem> items = tds.getAllTimetableItems();
                        tds.close();

                        if (position < items.size()) {
                            TimetableItem ti = items.get(position);
                            if (!ti.getSubject().trim().isEmpty()) {
                                this.subjectInput.setText(ti.getSubject());
                            }
                            if (!ti.getTeacher().trim().isEmpty()) {
                                this.teacherInput.setText(ti.getTeacher());
                            }
                            if (!ti.getRoom().trim().isEmpty()) {
                                this.roomInput.setText(ti.getRoom());
                            }
                        }
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
    }

    private void saveLesson() {
        int day = this.daySpinner.getSelectedItemPosition();
        int period = this.periodSpinner.getSelectedItemPosition();
        int position = (period * 5) + day + 1;

        TimetableDataSource tds = new TimetableDataSource(this);
        tds.open();
        tds.ensureInitialized();
        tds.updateTimetable(
                position,
                this.subjectInput.getText().toString(),
                this.teacherInput.getText().toString(),
                this.roomInput.getText().toString(),
                null);
        tds.close();

        TimetableAppWidgetProvider.requestWidgetUpdate(this);
        Toast.makeText(getApplicationContext(), getText(R.string.lesson_added), Toast.LENGTH_SHORT).show();
        setResult(RESULT_OK, getIntent());
        finish();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
