package com.example.watt2k;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database information
    private static final String DATABASE_NAME = "electricity.db";
    private static final int DATABASE_VERSION = 1;

    // Table name
    public static final String TABLE_BILLS = "bills";

    // Column names
    public static final String COL_ID = "id";
    public static final String COL_MONTH = "month";
    public static final String COL_UNITS = "units";
    public static final String COL_REBATE = "rebate";
    public static final String COL_TOTAL = "total_charges";
    public static final String COL_FINAL = "final_cost";

    // Constructor
    public DatabaseHelper(Context context) {

        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Create database table
    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_BILLS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_MONTH + " TEXT NOT NULL, "
                + COL_UNITS + " INTEGER NOT NULL, "
                + COL_REBATE + " INTEGER NOT NULL, "
                + COL_TOTAL + " REAL NOT NULL, "
                + COL_FINAL + " REAL NOT NULL, "
                + "CHECK (" + COL_UNITS + " BETWEEN 1 AND 1000), "
                + "CHECK (" + COL_REBATE + " BETWEEN 0 AND 5)"
                + ")";

        db.execSQL(createTable);
    }

    // Handle database version changes
    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion,
                          int newVersion) {

        // Add database migration here if the version changes.
        // Current database version is 1.
    }

    // CREATE: Insert a new bill
    public long insertBill(String month,
                           int units,
                           int rebate,
                           double totalCharges,
                           double finalCost) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COL_MONTH, month);
        values.put(COL_UNITS, units);
        values.put(COL_REBATE, rebate);
        values.put(COL_TOTAL, totalCharges);
        values.put(COL_FINAL, finalCost);

        return db.insert(TABLE_BILLS, null, values);
    }

    // READ: Retrieve all bills
    public Cursor getAllBills() {

        SQLiteDatabase db = getReadableDatabase();

        return db.query(
                TABLE_BILLS,
                null,
                null,
                null,
                null,
                null,
                COL_ID + " DESC"
        );
    }

    // READ: Retrieve a specific bill
    public Cursor getBillById(int id) {

        SQLiteDatabase db = getReadableDatabase();

        return db.query(
                TABLE_BILLS,
                null,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        );
    }

    // UPDATE: Edit an existing bill
    public int updateBill(int id,
                          String month,
                          int units,
                          int rebate,
                          double totalCharges,
                          double finalCost) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COL_MONTH, month);
        values.put(COL_UNITS, units);
        values.put(COL_REBATE, rebate);
        values.put(COL_TOTAL, totalCharges);
        values.put(COL_FINAL, finalCost);

        return db.update(
                TABLE_BILLS,
                values,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)}
        );
    }

    // DELETE: Remove a specific bill
    public int deleteBill(int id) {

        SQLiteDatabase db = getWritableDatabase();

        return db.delete(
                TABLE_BILLS,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)}
        );
    }
}

