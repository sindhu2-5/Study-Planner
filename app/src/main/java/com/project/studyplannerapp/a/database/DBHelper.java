package com.project.studyplannerapp.a.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "StudyPlanner.db";
    private static final int DB_VERSION = 1;

    private static final String TABLE_NAME = "day_status";

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String query = "CREATE TABLE " + TABLE_NAME + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "day TEXT, " +
                "subject TEXT, " +
                "status INTEGER)";

        db.execSQL(query);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public void saveStatus(String day, String subject, boolean status) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("day", day);
        values.put("subject", subject);
        values.put("status", status ? 1 : 0);

        db.delete(TABLE_NAME, "day=? AND subject=?", new String[]{day, subject});
        db.insert(TABLE_NAME, null, values);
    }

    public boolean getStatus(String day, String subject) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT status FROM " + TABLE_NAME + " WHERE day=? AND subject=?",
                new String[]{day, subject}
        );

        if (cursor.moveToFirst()) {
            boolean status = cursor.getInt(0) == 1;
            cursor.close();
            return status;
        }

        cursor.close();
        return false;
    }
}