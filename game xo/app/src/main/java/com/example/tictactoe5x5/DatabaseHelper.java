package com.example.tictactoe5x5;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Quản lý cơ sở dữ liệu SQLite lưu lịch sử các ván đấu.
 *
 * Cấu trúc bảng MATCH_HISTORY:
 *   _id        INTEGER PRIMARY KEY AUTOINCREMENT
 *   mode       TEXT    -- "PvP" hoặc "PvAI"
 *   result     TEXT    -- "X thắng", "O thắng", "Hòa", "Bạn thắng", "Máy thắng"
 *   total_moves INTEGER -- tổng số nước đã đi trong ván
 *   played_at  TEXT    -- thời gian kết thúc ván (định dạng "dd/MM/yyyy HH:mm")
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "gamecaro.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE = "match_history";
    public static final String COL_ID = "_id";
    public static final String COL_MODE = "mode";
    public static final String COL_RESULT = "result";
    public static final String COL_TOTAL_MOVES = "total_moves";
    public static final String COL_PLAYED_AT = "played_at";

    private static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_MODE + " TEXT NOT NULL, " +
                    COL_RESULT + " TEXT NOT NULL, " +
                    COL_TOTAL_MOVES + " INTEGER NOT NULL, " +
                    COL_PLAYED_AT + " TEXT NOT NULL)";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    /** Thêm 1 bản ghi lịch sử sau khi ván đấu kết thúc. */
    public void insertMatch(String mode, String result, int totalMoves) {
        String playedAt = new java.text.SimpleDateFormat(
                "dd/MM/yyyy HH:mm", java.util.Locale.getDefault())
                .format(new java.util.Date());

        ContentValues values = new ContentValues();
        values.put(COL_MODE, mode);
        values.put(COL_RESULT, result);
        values.put(COL_TOTAL_MOVES, totalMoves);
        values.put(COL_PLAYED_AT, playedAt);

        SQLiteDatabase db = getWritableDatabase();
        db.insert(TABLE, null, values);
        db.close();
    }

    /** Lấy toàn bộ lịch sử, ván mới nhất hiển thị đầu tiên. */
    public List<MatchRecord> getAllMatches() {
        List<MatchRecord> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE, null, null, null, null, null,
                COL_ID + " DESC");

        if (cursor.moveToFirst()) {
            do {
                MatchRecord record = new MatchRecord(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_MODE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_RESULT)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_TOTAL_MOVES)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_PLAYED_AT))
                );
                list.add(record);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    /** Xóa toàn bộ lịch sử. */
    public void clearHistory() {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE, null, null);
        db.close();
    }

    // -------------------------------------------------------
    // Model đơn giản đại diện cho 1 bản ghi lịch sử ván đấu
    // -------------------------------------------------------
    public static class MatchRecord {
        public final int id;
        public final String mode;
        public final String result;
        public final int totalMoves;
        public final String playedAt;

        public MatchRecord(int id, String mode, String result, int totalMoves, String playedAt) {
            this.id = id;
            this.mode = mode;
            this.result = result;
            this.totalMoves = totalMoves;
            this.playedAt = playedAt;
        }
    }
}