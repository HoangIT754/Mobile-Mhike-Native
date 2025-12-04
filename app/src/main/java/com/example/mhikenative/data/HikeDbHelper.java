package com.example.mhikenative.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.mhikenative.model.Hike;
import com.example.mhikenative.model.Observation;

import java.util.ArrayList;
import java.util.List;

public class HikeDbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "hikes.db";
    private static final int DATABASE_VERSION = 2;

    public static final String TABLE_HIKES = "hikes";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_LOCATION = "location";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_PARKING = "parking";
    public static final String COLUMN_LENGTH = "length";
    public static final String COLUMN_DIFFICULTY = "difficulty";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_WEATHER = "weather";
    public static final String COLUMN_MAX_GROUP_SIZE = "max_group_size";
    public static final String TABLE_OBSERVATIONS = "observations";
    public static final String COLUMN_OBS_HIKE_ID = "hike_id";
    public static final String COLUMN_OBS_TEXT = "observation";
    public static final String COLUMN_OBS_TIME = "obs_time";
    public static final String COLUMN_OBS_COMMENTS = "comments";


    private static final String SQL_CREATE =
            "CREATE TABLE " + TABLE_HIKES + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_NAME + " TEXT NOT NULL, " +
                    COLUMN_LOCATION + " TEXT NOT NULL, " +
                    COLUMN_DATE + " TEXT NOT NULL, " +
                    COLUMN_PARKING + " INTEGER NOT NULL, " +
                    COLUMN_LENGTH + " REAL NOT NULL, " +
                    COLUMN_DIFFICULTY + " TEXT NOT NULL, " +
                    COLUMN_DESCRIPTION + " TEXT, " +
                    COLUMN_WEATHER + " TEXT, " +
                    COLUMN_MAX_GROUP_SIZE + " INTEGER" +
                    ");";

    private static final String SQL_CREATE_OBS =
            "CREATE TABLE " + TABLE_OBSERVATIONS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_OBS_HIKE_ID + " INTEGER NOT NULL, " +
                    COLUMN_OBS_TEXT + " TEXT NOT NULL, " +
                    COLUMN_OBS_TIME + " TEXT NOT NULL, " +
                    COLUMN_OBS_COMMENTS + " TEXT" +
                    ");";


    public HikeDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE);
        db.execSQL(SQL_CREATE_OBS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_OBSERVATIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HIKES);
        onCreate(db);
    }

    // Insert
    public long insertHike(Hike hike) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, hike.getName());
        values.put(COLUMN_LOCATION, hike.getLocation());
        values.put(COLUMN_DATE, hike.getDate());
        values.put(COLUMN_PARKING, hike.isParking() ? 1 : 0);
        values.put(COLUMN_LENGTH, hike.getLengthKm());
        values.put(COLUMN_DIFFICULTY, hike.getDifficulty());
        values.put(COLUMN_DESCRIPTION, hike.getDescription());
        values.put(COLUMN_WEATHER, hike.getWeather());
        values.put(COLUMN_MAX_GROUP_SIZE, hike.getMaxGroupSize());

        return db.insert(TABLE_HIKES, null, values);
    }

    // Update
    public int updateHike(Hike hike) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, hike.getName());
        values.put(COLUMN_LOCATION, hike.getLocation());
        values.put(COLUMN_DATE, hike.getDate());
        values.put(COLUMN_PARKING, hike.isParking() ? 1 : 0);
        values.put(COLUMN_LENGTH, hike.getLengthKm());
        values.put(COLUMN_DIFFICULTY, hike.getDifficulty());
        values.put(COLUMN_DESCRIPTION, hike.getDescription());
        values.put(COLUMN_WEATHER, hike.getWeather());
        values.put(COLUMN_MAX_GROUP_SIZE, hike.getMaxGroupSize());

        String where = COLUMN_ID + " = ?";
        String[] args = { String.valueOf(hike.getId()) };

        return db.update(TABLE_HIKES, values, where, args);
    }

    // Delete 1 hike
    public int deleteHike(long id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_OBSERVATIONS, COLUMN_OBS_HIKE_ID + " = ?",
                new String[]{ String.valueOf(id) });
        String where = COLUMN_ID + " = ?";
        String[] args = { String.valueOf(id) };
        return db.delete(TABLE_HIKES, where, args);
    }

    // Delete all
    public void deleteAllHikes() {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_HIKES, null, null);
    }

    // Get all
    public List<Hike> getAllHikes() {
        List<Hike> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(TABLE_HIKES,
                null, null, null, null, null,
                COLUMN_NAME + " ASC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                String location = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE));
                int parkingInt = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PARKING));
                boolean parking = parkingInt == 1;
                double length = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LENGTH));
                String difficulty = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIFFICULTY));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION));
                String weather = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WEATHER));
                int maxGroup = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MAX_GROUP_SIZE));

                Hike hike = new Hike(id, name, location, date, parking, length,
                        difficulty, description, weather, maxGroup);
                list.add(hike);
            } while (cursor.moveToNext());

            cursor.close();
        }

        return list;
    }

    // Observation
    public long insertObservation(Observation obs) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_OBS_HIKE_ID, obs.getHikeId());
        values.put(COLUMN_OBS_TEXT, obs.getText());
        values.put(COLUMN_OBS_TIME, obs.getTime());
        values.put(COLUMN_OBS_COMMENTS, obs.getComments());
        return db.insert(TABLE_OBSERVATIONS, null, values);
    }

    public int updateObservation(Observation obs) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_OBS_HIKE_ID, obs.getHikeId());
        values.put(COLUMN_OBS_TEXT, obs.getText());
        values.put(COLUMN_OBS_TIME, obs.getTime());
        values.put(COLUMN_OBS_COMMENTS, obs.getComments());

        String where = COLUMN_ID + " = ?";
        String[] args = { String.valueOf(obs.getId()) };
        return db.update(TABLE_OBSERVATIONS, values, where, args);
    }

    public int deleteObservation(long id) {
        SQLiteDatabase db = getWritableDatabase();
        String where = COLUMN_ID + " = ?";
        String[] args = { String.valueOf(id) };
        return db.delete(TABLE_OBSERVATIONS, where, args);
    }

    public Observation getObservationById(long id) {
        SQLiteDatabase db = getReadableDatabase();
        String selection = COLUMN_ID + " = ?";
        String[] args = { String.valueOf(id) };

        Cursor cursor = db.query(TABLE_OBSERVATIONS,
                null, selection, args, null, null, null);

        Observation result = null;
        if (cursor != null && cursor.moveToFirst()) {
            long obsId = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID));
            long hikeId = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_OBS_HIKE_ID));
            String text = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBS_TEXT));
            String time = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBS_TIME));
            String comments = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBS_COMMENTS));
            result = new Observation(obsId, hikeId, text, time, comments);
            cursor.close();
        }
        return result;
    }

    public List<Observation> getObservationsForHike(long hikeId) {
        List<Observation> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        String selection = COLUMN_OBS_HIKE_ID + " = ?";
        String[] args = { String.valueOf(hikeId) };

        Cursor cursor = db.query(TABLE_OBSERVATIONS,
                null, selection, args, null, null,
                COLUMN_OBS_TIME + " DESC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                long obsId = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID));
                long hId = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_OBS_HIKE_ID));
                String text = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBS_TEXT));
                String time = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBS_TIME));
                String comments = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBS_COMMENTS));
                list.add(new Observation(obsId, hId, text, time, comments));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }

    public List<Hike> searchHikesByName(String keyword) {
        List<Hike> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        String selection = COLUMN_NAME + " LIKE ?";
        // first few letters
        String[] args = { keyword + "%" };

        Cursor cursor = db.query(TABLE_HIKES,
                null, selection, args, null, null,
                COLUMN_NAME + " ASC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                String location = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE));
                int parkingInt = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PARKING));
                boolean parking = parkingInt == 1;
                double length = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LENGTH));
                String difficulty = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIFFICULTY));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION));
                String weather = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WEATHER));
                int maxGroup = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MAX_GROUP_SIZE));

                list.add(new Hike(id, name, location, date, parking, length,
                        difficulty, description, weather, maxGroup));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }
}
