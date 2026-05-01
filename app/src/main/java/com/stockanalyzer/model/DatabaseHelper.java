package com.stockanalyzer.model;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "stock_analyzer.db";
    private static final int DB_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE watchlist (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "stock_code TEXT NOT NULL UNIQUE, " +
                "stock_name TEXT, " +
                "add_time INTEGER, " +
                "remark TEXT)");

        db.execSQL("CREATE TABLE strategy (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "params_json TEXT, " +
                "create_time INTEGER)");

        db.execSQL("CREATE TABLE filter (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "conditions_json TEXT, " +
                "create_time INTEGER)");

        db.execSQL("CREATE TABLE history (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "stock_code TEXT NOT NULL, " +
                "date TEXT, " +
                "action TEXT, " +
                "price REAL, " +
                "note TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS watchlist");
        db.execSQL("DROP TABLE IF EXISTS strategy");
        db.execSQL("DROP TABLE IF EXISTS filter");
        db.execSQL("DROP TABLE IF EXISTS history");
        onCreate(db);
    }

    // === Watchlist CRUD ===

    public long addWatchlist(String stockCode, String stockName, String remark) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("stock_code", stockCode);
        values.put("stock_name", stockName);
        values.put("add_time", System.currentTimeMillis());
        values.put("remark", remark);
        return db.insert("watchlist", null, values);
    }

    public boolean removeWatchlist(String stockCode) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete("watchlist", "stock_code = ?", new String[]{stockCode}) > 0;
    }

    public boolean isInWatchlist(String stockCode) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query("watchlist", new String[]{"id"},
                "stock_code = ?", new String[]{stockCode}, null, null, null);
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    public List<WatchlistEntry> getWatchlist() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query("watchlist", null, null, null, null, null, "add_time DESC");
        List<WatchlistEntry> list = new ArrayList<>();
        while (cursor.moveToNext()) {
            WatchlistEntry entry = new WatchlistEntry();
            entry.setId(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
            entry.setStockCode(cursor.getString(cursor.getColumnIndexOrThrow("stock_code")));
            entry.setStockName(cursor.getString(cursor.getColumnIndexOrThrow("stock_name")));
            entry.setAddTime(cursor.getLong(cursor.getColumnIndexOrThrow("add_time")));
            entry.setRemark(cursor.getString(cursor.getColumnIndexOrThrow("remark")));
            list.add(entry);
        }
        cursor.close();
        return list;
    }

    // === Strategy CRUD ===

    public long saveStrategy(String name, String paramsJson) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("params_json", paramsJson);
        values.put("create_time", System.currentTimeMillis());
        return db.insert("strategy", null, values);
    }

    public List<Strategy> getStrategies() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query("strategy", null, null, null, null, null, "create_time DESC");
        List<Strategy> list = new ArrayList<>();
        while (cursor.moveToNext()) {
            Strategy s = new Strategy();
            s.setId(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
            s.setName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
            s.setParamsJson(cursor.getString(cursor.getColumnIndexOrThrow("params_json")));
            s.setCreateTime(cursor.getLong(cursor.getColumnIndexOrThrow("create_time")));
            list.add(s);
        }
        cursor.close();
        return list;
    }

    public boolean deleteStrategy(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete("strategy", "id = ?", new String[]{String.valueOf(id)}) > 0;
    }

    // === Filter CRUD ===

    public long saveFilter(String name, String conditionsJson) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("conditions_json", conditionsJson);
        values.put("create_time", System.currentTimeMillis());
        return db.insert("filter", null, values);
    }

    public List<FilterCondition> getFilters() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query("filter", null, null, null, null, null, "create_time DESC");
        List<FilterCondition> list = new ArrayList<>();
        while (cursor.moveToNext()) {
            FilterCondition f = new FilterCondition();
            f.setId(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
            f.setName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
            f.setConditionsJson(cursor.getString(cursor.getColumnIndexOrThrow("conditions_json")));
            f.setCreateTime(cursor.getLong(cursor.getColumnIndexOrThrow("create_time")));
            list.add(f);
        }
        cursor.close();
        return list;
    }

    public boolean deleteFilter(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete("filter", "id = ?", new String[]{String.valueOf(id)}) > 0;
    }

    // === History CRUD ===

    public long addHistory(String stockCode, String date, String action, double price, String note) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("stock_code", stockCode);
        values.put("date", date);
        values.put("action", action);
        values.put("price", price);
        values.put("note", note);
        return db.insert("history", null, values);
    }
}
