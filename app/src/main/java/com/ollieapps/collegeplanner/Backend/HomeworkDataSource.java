package com.ollieapps.collegeplanner.Backend;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;
import java.util.List;

public class HomeworkDataSource {
    private final String[] allColumns = {
            HomeworkSQLiteHelper.COLUMN_ID,
            HomeworkSQLiteHelper.COLUMN_DATA,
            HomeworkSQLiteHelper.COLUMN_DUEDATE,
            HomeworkSQLiteHelper.COLUMN_TEACHER,
            HomeworkSQLiteHelper.COLUMN_SUBJECT,
            HomeworkSQLiteHelper.COLUMN_PRIORITY
    };
    private SQLiteDatabase database;
    private final HomeworkSQLiteHelper dbHelper;

    public HomeworkDataSource(Context context) {
        this.dbHelper = new HomeworkSQLiteHelper(context);
    }

    public void open() throws SQLException {
        this.database = this.dbHelper.getWritableDatabase();
    }

    public void close() {
        this.dbHelper.close();
    }

    public HomeworkItem createHomework(String data, String dueDate, String teacher, String subject, String priority) {
        ContentValues values = new ContentValues();
        values.put(HomeworkSQLiteHelper.COLUMN_DATA, data);
        values.put(HomeworkSQLiteHelper.COLUMN_DUEDATE, dueDate);
        values.put(HomeworkSQLiteHelper.COLUMN_TEACHER, teacher);
        values.put(HomeworkSQLiteHelper.COLUMN_SUBJECT, subject);
        values.put(HomeworkSQLiteHelper.COLUMN_PRIORITY, priority);
        long insertId = this.database.insert(HomeworkSQLiteHelper.TABLE_HOMEWORK, null, values);
        try (Cursor cursor = this.database.query(
                HomeworkSQLiteHelper.TABLE_HOMEWORK,
                this.allColumns,
                HomeworkSQLiteHelper.COLUMN_ID + " = ?",
                new String[]{String.valueOf(insertId)},
                null, null, null)) {
            if (cursor.moveToFirst()) {
                return cursorToHomeworkItem(cursor);
            }
        }
        return null;
    }

    public HomeworkItem updateHomework(long id, String data, String dueDate, String teacher, String subject, String priority) {
        ContentValues values = new ContentValues();
        values.put(HomeworkSQLiteHelper.COLUMN_DATA, data);
        values.put(HomeworkSQLiteHelper.COLUMN_DUEDATE, dueDate);
        values.put(HomeworkSQLiteHelper.COLUMN_TEACHER, teacher);
        values.put(HomeworkSQLiteHelper.COLUMN_SUBJECT, subject);
        values.put(HomeworkSQLiteHelper.COLUMN_PRIORITY, priority);
        this.database.update(
                HomeworkSQLiteHelper.TABLE_HOMEWORK,
                values,
                HomeworkSQLiteHelper.COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)});
        try (Cursor cursor = this.database.query(
                HomeworkSQLiteHelper.TABLE_HOMEWORK,
                this.allColumns,
                HomeworkSQLiteHelper.COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)},
                null, null, null)) {
            if (cursor.moveToFirst()) {
                return cursorToHomeworkItem(cursor);
            }
        }
        return null;
    }

    public void deleteHomeworkItem(HomeworkItem homeworkItem) {
        long id = homeworkItem.getId();
        this.database.delete(
                HomeworkSQLiteHelper.TABLE_HOMEWORK,
                HomeworkSQLiteHelper.COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    /**
     * Replaces all homework items atomically inside a database transaction.
     */
    public void replaceAllHomeworkItems(List<HomeworkItem> items) {
        this.database.beginTransaction();
        try {
            this.database.delete(HomeworkSQLiteHelper.TABLE_HOMEWORK, null, null);
            for (HomeworkItem item : items) {
                ContentValues values = new ContentValues();
                values.put(HomeworkSQLiteHelper.COLUMN_DATA, item.getData());
                values.put(HomeworkSQLiteHelper.COLUMN_DUEDATE, item.getDueDate());
                values.put(HomeworkSQLiteHelper.COLUMN_TEACHER, item.getTeacher());
                values.put(HomeworkSQLiteHelper.COLUMN_SUBJECT, item.getSubject());
                values.put(HomeworkSQLiteHelper.COLUMN_PRIORITY, item.getPriority());
                this.database.insert(HomeworkSQLiteHelper.TABLE_HOMEWORK, null, values);
            }
            this.database.setTransactionSuccessful();
        } finally {
            this.database.endTransaction();
        }
    }

    public ArrayList<HomeworkItem> getAllHomeworkItems() {
        ArrayList<HomeworkItem> homeworkItems = new ArrayList<>();
        try (Cursor cursor = this.database.query(
                HomeworkSQLiteHelper.TABLE_HOMEWORK,
                this.allColumns,
                null, null, null, null,
                HomeworkSQLiteHelper.COLUMN_DUEDATE + " ASC")) {
            if (cursor.moveToFirst()) {
                while (!cursor.isAfterLast()) {
                    homeworkItems.add(cursorToHomeworkItem(cursor));
                    cursor.moveToNext();
                }
            }
        }
        return homeworkItems;
    }

    private HomeworkItem cursorToHomeworkItem(Cursor cursor) {
        HomeworkItem homeworkItem = new HomeworkItem();
        homeworkItem.setId(cursor.getLong(0));
        homeworkItem.setData(cursor.getString(1));
        homeworkItem.setDueDate(cursor.getString(2));
        homeworkItem.setTeacher(cursor.getString(3));
        homeworkItem.setSubject(cursor.getString(4));
        homeworkItem.setPriority(cursor.getString(5));
        return homeworkItem;
    }
}
