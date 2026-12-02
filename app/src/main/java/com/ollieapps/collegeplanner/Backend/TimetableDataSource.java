package com.ollieapps.collegeplanner.Backend;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;
import java.util.List;

public class TimetableDataSource {
    private static final int TIMETABLE_SLOT_COUNT = 26;
    private final String[] allColumns = {
            TimetableSQLiteHelper.COLUMN_ID,
            TimetableSQLiteHelper.COLUMN_SUBJECT,
            TimetableSQLiteHelper.COLUMN_TEACHER,
            TimetableSQLiteHelper.COLUMN_ROOM,
            TimetableSQLiteHelper.COLUMN_COLOUR
    };
    private SQLiteDatabase database;
    private final TimetableSQLiteHelper dbHelper;

    public TimetableDataSource(Context context) {
        this.dbHelper = new TimetableSQLiteHelper(context);
    }

    public void open() throws SQLException {
        this.database = this.dbHelper.getWritableDatabase();
    }

    public void close() {
        this.dbHelper.close();
    }

    public void ensureInitialized() {
        ArrayList<TimetableItem> existing = getAllTimetableItems();
        for (int i = existing.size(); i < TIMETABLE_SLOT_COUNT; i++) {
            createTimetableFirstRun();
        }
    }

    public TimetableItem updateTimetable(Integer id, String subject, String teacher, String room, String colour) {
        ContentValues values = new ContentValues();
        values.put(TimetableSQLiteHelper.COLUMN_SUBJECT, subject != null ? subject : "");
        values.put(TimetableSQLiteHelper.COLUMN_TEACHER, teacher != null ? teacher : "");
        values.put(TimetableSQLiteHelper.COLUMN_ROOM, room != null ? room : "");
        values.put(TimetableSQLiteHelper.COLUMN_COLOUR, colour);
        this.database.update(
                TimetableSQLiteHelper.TABLE_TIMETABLE,
                values,
                TimetableSQLiteHelper.COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)});
        try (Cursor cursor = this.database.query(
                TimetableSQLiteHelper.TABLE_TIMETABLE,
                this.allColumns,
                TimetableSQLiteHelper.COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)},
                null, null, null)) {
            if (cursor.moveToFirst()) {
                return cursorToTimetableItem(cursor);
            }
        }
        return null;
    }

    public ArrayList<TimetableItem> getAllTimetableItems() {
        ArrayList<TimetableItem> timetableItems = new ArrayList<>();
        try (Cursor cursor = this.database.query(
                TimetableSQLiteHelper.TABLE_TIMETABLE,
                this.allColumns,
                null, null, null, null,
                TimetableSQLiteHelper.COLUMN_ID + " ASC")) {
            if (cursor.moveToFirst()) {
                while (!cursor.isAfterLast()) {
                    timetableItems.add(cursorToTimetableItem(cursor));
                    cursor.moveToNext();
                }
            }
        }
        return timetableItems;
    }

    private TimetableItem cursorToTimetableItem(Cursor cursor) {
        TimetableItem timetableItem = new TimetableItem();
        timetableItem.setId(cursor.getInt(0));
        timetableItem.setSubject(cursor.getString(1));
        timetableItem.setTeacher(cursor.getString(2));
        timetableItem.setRoom(cursor.getString(3));
        timetableItem.setColour(cursor.getString(4));
        return timetableItem;
    }

    public void createTimetableFirstRun() {
        ContentValues values = new ContentValues();
        values.put(TimetableSQLiteHelper.COLUMN_SUBJECT, " ");
        values.put(TimetableSQLiteHelper.COLUMN_TEACHER, " ");
        values.put(TimetableSQLiteHelper.COLUMN_ROOM, " ");
        values.put(TimetableSQLiteHelper.COLUMN_COLOUR, " ");
        this.database.insert(TimetableSQLiteHelper.TABLE_TIMETABLE, null, values);
    }

    /**
     * Replaces timetable slots atomically inside a database transaction.
     */
    public void replaceAllTimetableItems(List<TimetableItem> items) {
        this.database.beginTransaction();
        try {
            ensureInitialized();
            for (int i = 0; i < TIMETABLE_SLOT_COUNT; i++) {
                TimetableItem source = i < items.size() ? items.get(i) : null;
                ContentValues values = new ContentValues();
                values.put(TimetableSQLiteHelper.COLUMN_SUBJECT, source != null ? source.getSubject() : " ");
                values.put(TimetableSQLiteHelper.COLUMN_TEACHER, source != null ? source.getTeacher() : " ");
                values.put(TimetableSQLiteHelper.COLUMN_ROOM, source != null ? source.getRoom() : " ");
                values.put(TimetableSQLiteHelper.COLUMN_COLOUR, source != null ? source.getColour() : " ");
                this.database.update(
                        TimetableSQLiteHelper.TABLE_TIMETABLE,
                        values,
                        TimetableSQLiteHelper.COLUMN_ID + " = ?",
                        new String[]{String.valueOf(i + 1)});
            }
            this.database.setTransactionSuccessful();
        } finally {
            this.database.endTransaction();
        }
    }
}
