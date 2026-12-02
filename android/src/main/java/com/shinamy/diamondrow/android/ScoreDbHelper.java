package com.shinamy.diamondrow.android;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Lectures 10 & 11: SQLite Деректер базасы, SQLiteOpenHelper, Query, Insert, Update, Delete.
 */
public class ScoreDbHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "diamond_row.db";
    public static final int DATABASE_VERSION = 1;

    public static final String TABLE_SCORES = "scores";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_PLAYER = "player_name";
    public static final String COLUMN_SCORE = "score";
    public static final String COLUMN_DATE = "play_date";

    public ScoreDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_SCORES + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_PLAYER + " TEXT, " +
                COLUMN_SCORE + " INTEGER, " +
                COLUMN_DATE + " TEXT)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SCORES);
        onCreate(db);
    }

    public long insertScore(String playerName, int score, String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PLAYER, playerName);
        values.put(COLUMN_SCORE, score);
        values.put(COLUMN_DATE, date);
        long id = db.insert(TABLE_SCORES, null, values);
        db.close();
        return id;
    }

    public Cursor getAllScores() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_SCORES, null, null, null, null, null, COLUMN_SCORE + " DESC");
    }

    public int updateScoreRecord(long id, String newName, int newScore) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PLAYER, newName);
        values.put(COLUMN_SCORE, newScore);
        int rows = db.update(TABLE_SCORES, values, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    public void deleteScore(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_SCORES, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void clearAllScores() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_SCORES, null, null);
        db.close();
    }
}
