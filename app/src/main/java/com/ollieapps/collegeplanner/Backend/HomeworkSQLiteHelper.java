package com.ollieapps.collegeplanner.Backend;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class HomeworkSQLiteHelper extends SQLiteOpenHelper {
    public static final String COLUMN_DATA = "data";
    public static final String COLUMN_DUEDATE = "duedate";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_PRIORITY = "priority";
    public static final String COLUMN_SUBJECT = "subject";
    public static final String COLUMN_TEACHER = "teacher";
    public static final String TABLE_HOMEWORK = "homework";

    private static final String DATABASE_NAME = "homework.db";
    private static final int DATABASE_VERSION = 2;
    private static final String DATABASE_CREATE =
            "create table " + TABLE_HOMEWORK + "("
                    + COLUMN_ID + " integer primary key autoincrement, "
                    + COLUMN_DATA + " text not null, "
                    + COLUMN_DUEDATE + " text, "
                    + COLUMN_TEACHER + " text, "
                    + COLUMN_SUBJECT + " text, "
                    + COLUMN_PRIORITY + " text);";

    public HomeworkSQLiteHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase database) {
        database.execSQL(DATABASE_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w(HomeworkSQLiteHelper.class.getName(),
                "Upgrading database from version " + oldVersion + " to " + newVersion
                        + ", which will destroy all old data");
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HOMEWORK);
        onCreate(db);
    }
}
