package com.example.simpleeventmanager;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "EventTracker.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_EVENTS = "events";
    private static final String COL_ID = "id";
    private static final String COL_NAME = "name";
    private static final String COL_DATE = "date";
    private static final String COL_LOCATION = "location";
    private static final String COL_ORGANISER = "organiser";
    private static final String COL_TYPE = "type";
    private static final String COL_STATUS = "status";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_EVENTS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NAME + " TEXT NOT NULL, " +
                COL_DATE + " TEXT NOT NULL, " +
                COL_LOCATION + " TEXT NOT NULL, " +
                COL_ORGANISER + " TEXT NOT NULL, " +
                COL_TYPE + " TEXT NOT NULL, " +
                COL_STATUS + " TEXT NOT NULL)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EVENTS);
        onCreate(db);
    }

    // 1. Thêm sự kiện mới
    public long insertEvent(Event event) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NAME, event.getName());
        values.put(COL_DATE, event.getDate());
        values.put(COL_LOCATION, event.getLocation());
        values.put(COL_ORGANISER, event.getOrganiser());
        values.put(COL_TYPE, event.getType());
        values.put(COL_STATUS, event.getStatus());
        return db.insert(TABLE_EVENTS, null, values);
    }

    // 2. Lấy toàn bộ danh sách sự kiện từ DB
    public List<Event> getAllEvents() {
        List<Event> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_EVENTS, null, null, null, null, null, COL_ID + " DESC");

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE));
                String location = cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCATION));
                String organiser = cursor.getString(cursor.getColumnIndexOrThrow(COL_ORGANISER));
                String type = cursor.getString(cursor.getColumnIndexOrThrow(COL_TYPE));
                String status = cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS));

                list.add(new Event(id, name, date, location, organiser, type, status));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // 3. Cập nhật sự kiện
    public int updateEvent(Event event) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NAME, event.getName());
        values.put(COL_DATE, event.getDate());
        values.put(COL_LOCATION, event.getLocation());
        values.put(COL_ORGANISER, event.getOrganiser());
        values.put(COL_TYPE, event.getType());
        values.put(COL_STATUS, event.getStatus());
        return db.update(TABLE_EVENTS, values, COL_ID + " = ?", new String[]{String.valueOf(event.getId())});
    }

    // 4. Xóa sự kiện
    public void deleteEvent(int eventId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_EVENTS, COL_ID + " = ?", new String[]{String.valueOf(eventId)});
    }
}