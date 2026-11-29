package com.ollieapps.collegeplanner.Backend;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class TimetableSQLiteHelper extends SQLiteOpenHelper {
    public static final String COLUMN_COLOUR = "colour";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_ROOM = "room";
    public static final String COLUMN_SUBJECT = "subject";
    public static final String COLUMN_TEACHER = "teacher";
    // Preserved table name "homework" inside timetable.db for seamless upgrade from version 6.
    public static final String TABLE_TIMETABLE = "homework";

    private static final String DATABASE_NAME = "timetable.db";
    private static final int DATABASE_VERSION = 3;
    private static final String DATABASE_CREATE =
            "create table " + TABLE_TIMETABLE + "("
                    + COLUMN_ID + " integer primary key autoincrement, "
                    + COLUMN_SUBJECT + " text not null, "
                    + COLUMN_TEACHER + " text, "
                    + COLUMN_ROOM + " text, "
                    + COLUMN_COLOUR + " text);";

    public TimetableSQLiteHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase database) {
        database.execSQL(DATABASE_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w(TimetableSQLiteHelper.class.getName(),
                "Upgrading database from version " + oldVersion + " to " + newVersion
                        + ", which will destroy all old data");
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TIMETABLE);
        onCreate(db);
    }
}
