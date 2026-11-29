package com.ollieapps.collegeplanner.Activities;

import android.app.DatePickerDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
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
import com.ollieapps.collegeplanner.Backend.HomeworkDataSource;
import com.ollieapps.collegeplanner.Backend.HomeworkItem;
import com.ollieapps.collegeplanner.R;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

public class HomeworkAddActivity extends AppCompatActivity {
    public static final String EXTRA_ID = "EXTRA_ID";

    private int day;
    private int month;
    private int year;
    private long editingId = -1L;

    private TextView displayDate;
    private EditText itemInput;
    private EditText subjectInput;
    private EditText teacherInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(
                this,
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT));
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_homework_add);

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
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.homework_add_root), (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(0, 0, 0, insets.bottom);
            return windowInsets;
        });

        this.displayDate = findViewById(R.id.homework_add_duedate_text);
        this.itemInput = findViewById(R.id.homework_new_item_data);
        this.subjectInput = findViewById(R.id.homework_new_item_subject);
        this.teacherInput = findViewById(R.id.homework_new_item_teacher);

        Button btnChangeDate = findViewById(R.id.homework_add_duedate_button);
        btnChangeDate.setOnClickListener(v -> showDatePickerDialog());

        Button btnSave = findViewById(R.id.homework_add_button);
        btnSave.setOnClickListener(v -> saveHomework());

        Calendar cal = Calendar.getInstance(TimeZone.getDefault());
        this.day = cal.get(Calendar.DAY_OF_MONTH);
        this.month = cal.get(Calendar.MONTH);
        this.year = cal.get(Calendar.YEAR);

        Bundle extras = getIntent().getExtras();
        if (extras != null && extras.containsKey(EXTRA_ID)) {
            loadExistingHomework(extras);
        } else {
            updateDateDisplay();
        }
    }

    private void loadExistingHomework(Bundle extras) {
        String idStr = extras.getString(EXTRA_ID);
        String posStr = extras.getString("EXTRA_POSITION");
        try {
            if (idStr != null) {
                this.editingId = Long.parseLong(idStr);
            }
        } catch (NumberFormatException ignored) {
            this.editingId = -1L;
        }

        HomeworkDataSource hds = new HomeworkDataSource(this);
        hds.open();
        ArrayList<HomeworkItem> allItems = hds.getAllHomeworkItems();
        hds.close();

        HomeworkItem target = null;
        if (this.editingId >= 0) {
            for (HomeworkItem hi : allItems) {
                if (hi.getId() == this.editingId) {
                    target = hi;
                    break;
                }
            }
        }
        if (target == null && posStr != null) {
            try {
                int pos = Integer.parseInt(posStr);
                if (pos >= 0 && pos < allItems.size()) {
                    target = allItems.get(pos);
                    this.editingId = target.getId();
                }
            } catch (NumberFormatException ignored) {
            }
        }

        if (target != null) {
            String[] parts = target.getDueDate().trim().split("-", 3);
            if (parts.length == 3) {
                try {
                    this.year = Integer.parseInt(parts[0].trim());
                    this.month = Integer.parseInt(parts[1].trim()) - 1;
                    this.day = Integer.parseInt(parts[2].trim());
                } catch (NumberFormatException ignored) {
                }
            }
            if (!target.getData().trim().isEmpty()) {
                this.itemInput.setText(target.getData());
            }
            if (!target.getTeacher().trim().isEmpty()) {
                this.teacherInput.setText(target.getTeacher());
            }
            if (!target.getSubject().trim().isEmpty()) {
                this.subjectInput.setText(target.getSubject());
            }
        }
        updateDateDisplay();
    }

    private void updateDateDisplay() {
        this.displayDate.setText(String.format(Locale.US, "%02d-%02d-%04d", this.day, this.month + 1, this.year));
    }

    private void showDatePickerDialog() {
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    this.year = selectedYear;
                    this.month = selectedMonth;
                    this.day = selectedDay;
                    updateDateDisplay();
                },
                this.year,
                this.month,
                this.day);
        dialog.show();
    }

    private void saveHomework() {
        String dataText = this.itemInput.getText().toString().trim();
        if (dataText.isEmpty()) {
            Toast.makeText(this, getText(R.string.please_add_homework_item), Toast.LENGTH_SHORT).show();
            return;
        }
        String subjectText = this.subjectInput.getText().toString().trim();
        String teacherText = this.teacherInput.getText().toString().trim();
        String dueDateIso = String.format(Locale.US, "%04d-%02d-%02d", this.year, this.month + 1, this.day);

        HomeworkDataSource hds = new HomeworkDataSource(this);
        hds.open();
        if (this.editingId < 0) {
            hds.createHomework(dataText, dueDateIso, teacherText, subjectText, null);
            Toast.makeText(getApplicationContext(), getText(R.string.homework_added), Toast.LENGTH_SHORT).show();
        } else {
            hds.updateHomework(this.editingId, dataText, dueDateIso, teacherText, subjectText, null);
            Toast.makeText(getApplicationContext(), getText(R.string.homework_saved), Toast.LENGTH_SHORT).show();
        }
        hds.close();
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
