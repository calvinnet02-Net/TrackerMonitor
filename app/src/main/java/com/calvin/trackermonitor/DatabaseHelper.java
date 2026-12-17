package com.calvin.trackermonitor;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.database.Cursor;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "tracker_monitor.db";
    private static final int DB_VERSION = 1;

    public DatabaseHelper(Context context) { super(context, DB_NAME, null, DB_VERSION); }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE trips (id INTEGER PRIMARY KEY AUTOINCREMENT, started_at TEXT NOT NULL, ended_at TEXT, status TEXT NOT NULL)");
        db.execSQL("CREATE TABLE location_points (id INTEGER PRIMARY KEY AUTOINCREMENT, trip_id INTEGER NOT NULL, latitude REAL NOT NULL, longitude REAL NOT NULL, accuracy REAL, speed REAL, recorded_at TEXT NOT NULL, FOREIGN KEY(trip_id) REFERENCES trips(id))");
        db.execSQL("CREATE INDEX idx_points_trip ON location_points(trip_id)");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) { }

    public synchronized long startTrip(String time) {
        ContentValues v = new ContentValues();
        v.put("started_at", time); v.put("status", "ACTIVE");
        return getWritableDatabase().insert("trips", null, v);
    }

    public synchronized void addPoint(long tripId, double lat, double lon, float accuracy, float speed, String time) {
        ContentValues v = new ContentValues();
        v.put("trip_id", tripId); v.put("latitude", lat); v.put("longitude", lon);
        v.put("accuracy", accuracy); v.put("speed", speed); v.put("recorded_at", time);
        getWritableDatabase().insert("location_points", null, v);
    }

    public synchronized void finishTrip(long tripId, String time) {
        ContentValues v = new ContentValues();
        v.put("ended_at", time); v.put("status", "FINISHED");
        getWritableDatabase().update("trips", v, "id=?", new String[]{String.valueOf(tripId)});
    }

    public int getPointCount() {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM location_points", null)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    public Cursor getRecentTrips() {
        return getReadableDatabase().rawQuery(
            "SELECT t.id, t.started_at, t.ended_at, t.status, COUNT(p.id) AS points " +
            "FROM trips t LEFT JOIN location_points p ON p.trip_id=t.id " +
            "GROUP BY t.id ORDER BY t.id DESC LIMIT 20", null);
    }
}
