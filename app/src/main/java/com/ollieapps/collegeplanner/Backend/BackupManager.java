package com.ollieapps.collegeplanner.Backend;

import android.content.Context;
import com.ollieapps.collegeplanner.TimetableAppWidgetProvider;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Serializes and restores College Planner timetable and homework data as versioned JSON.
 */
public final class BackupManager {
    public static final int SCHEMA_VERSION = 1;

    private static final String KEY_SCHEMA_VERSION = "schemaVersion";
    private static final String KEY_EXPORTED_AT = "exportedAt";
    private static final String KEY_TIMETABLE = "timetable";
    private static final String KEY_HOMEWORK = "homework";

    private BackupManager() {
    }

    public static final class BackupPayload {
        public final int schemaVersion;
        public final String exportedAt;
        public final List<TimetableItem> timetable;
        public final List<HomeworkItem> homework;

        public BackupPayload(int schemaVersion, String exportedAt,
                             List<TimetableItem> timetable, List<HomeworkItem> homework) {
            this.schemaVersion = schemaVersion;
            this.exportedAt = exportedAt;
            this.timetable = timetable;
            this.homework = homework;
        }
    }

    /**
     * Exports all timetable slots and homework items from local SQLite storage into JSON.
     */
    public static String exportToJson(Context context) throws JSONException {
        TimetableDataSource tds = new TimetableDataSource(context);
        List<TimetableItem> timetable;
        tds.open();
        try {
            tds.ensureInitialized();
            timetable = tds.getAllTimetableItems();
        } finally {
            tds.close();
        }

        HomeworkDataSource hds = new HomeworkDataSource(context);
        List<HomeworkItem> homework;
        hds.open();
        try {
            homework = hds.getAllHomeworkItems();
        } finally {
            hds.close();
        }

        return serialize(timetable, homework, currentUtcIsoTimestamp());
    }

    /**
     * Validates a backup JSON string and atomically replaces local SQLite data.
     */
    public static void importFromJson(Context context, String json) throws JSONException {
        BackupPayload payload = deserialize(json);

        TimetableDataSource tds = new TimetableDataSource(context);
        tds.open();
        try {
            tds.replaceAllTimetableItems(payload.timetable);
        } finally {
            tds.close();
        }

        HomeworkDataSource hds = new HomeworkDataSource(context);
        hds.open();
        try {
            hds.replaceAllHomeworkItems(payload.homework);
        } finally {
            hds.close();
        }

        TimetableAppWidgetProvider.requestWidgetUpdate(context);
    }

    public static String serialize(List<TimetableItem> timetable, List<HomeworkItem> homework,
                                   String exportedAtIso) throws JSONException {
        JSONObject root = new JSONObject();
        root.put(KEY_SCHEMA_VERSION, SCHEMA_VERSION);
        root.put(KEY_EXPORTED_AT, exportedAtIso != null ? exportedAtIso : "");

        JSONArray timetableArray = new JSONArray();
        if (timetable != null) {
            for (TimetableItem item : timetable) {
                JSONObject obj = new JSONObject();
                obj.put("id", item.getId());
                obj.put("subject", item.getSubject());
                obj.put("teacher", item.getTeacher());
                obj.put("room", item.getRoom());
                obj.put("colour", item.getColour() != null ? item.getColour() : JSONObject.NULL);
                timetableArray.put(obj);
            }
        }
        root.put(KEY_TIMETABLE, timetableArray);

        JSONArray homeworkArray = new JSONArray();
        if (homework != null) {
            for (HomeworkItem item : homework) {
                JSONObject obj = new JSONObject();
                obj.put("data", item.getData());
                obj.put("dueDate", item.getDueDate());
                obj.put("subject", item.getSubject());
                obj.put("teacher", item.getTeacher());
                obj.put("priority", item.getPriority() != null ? item.getPriority() : JSONObject.NULL);
                homeworkArray.put(obj);
            }
        }
        root.put(KEY_HOMEWORK, homeworkArray);

        return root.toString(2);
    }

    public static BackupPayload deserialize(String json) throws JSONException {
        if (json == null || json.trim().isEmpty()) {
            throw new JSONException("Backup JSON is empty");
        }
        JSONObject root = new JSONObject(json);
        if (!root.has(KEY_SCHEMA_VERSION)) {
            throw new JSONException("Missing schemaVersion");
        }
        int schemaVersion = root.getInt(KEY_SCHEMA_VERSION);
        if (schemaVersion != SCHEMA_VERSION) {
            throw new JSONException("Unsupported schemaVersion: " + schemaVersion);
        }

        String exportedAt = root.optString(KEY_EXPORTED_AT, "");

        JSONArray timetableArray = root.getJSONArray(KEY_TIMETABLE);
        List<TimetableItem> timetable = new ArrayList<>(timetableArray.length());
        for (int i = 0; i < timetableArray.length(); i++) {
            JSONObject obj = timetableArray.getJSONObject(i);
            TimetableItem item = new TimetableItem();
            item.setId(obj.optInt("id", i + 1));
            item.setSubject(obj.optString("subject", ""));
            item.setTeacher(obj.optString("teacher", ""));
            item.setRoom(obj.optString("room", ""));
            item.setColour(obj.isNull("colour") ? null : obj.optString("colour", null));
            timetable.add(item);
        }

        JSONArray homeworkArray = root.getJSONArray(KEY_HOMEWORK);
        List<HomeworkItem> homework = new ArrayList<>(homeworkArray.length());
        for (int i = 0; i < homeworkArray.length(); i++) {
            JSONObject obj = homeworkArray.getJSONObject(i);
            String data = obj.optString("data", "");
            if (data.trim().isEmpty()) {
                throw new JSONException("Homework item at index " + i + " is missing data");
            }
            HomeworkItem item = new HomeworkItem();
            item.setData(data);
            item.setDueDate(obj.optString("dueDate", ""));
            item.setSubject(obj.optString("subject", ""));
            item.setTeacher(obj.optString("teacher", ""));
            item.setPriority(obj.isNull("priority") ? null : obj.optString("priority", null));
            homework.add(item);
        }

        return new BackupPayload(schemaVersion, exportedAt, timetable, homework);
    }

    private static String currentUtcIsoTimestamp() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        return sdf.format(new Date());
    }
}
