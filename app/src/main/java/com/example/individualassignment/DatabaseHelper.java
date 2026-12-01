package com.example.individualassignment;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "WattWise.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_BILLS = "bills";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Create database table
    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_BILLS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "month TEXT, " +
                "units INTEGER, " +
                "totalCharges REAL, " +
                "rebate INTEGER, " +
                "finalCost REAL)";

        db.execSQL(createTable);
    }

    // Upgrade database
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILLS);
        onCreate(db);
    }

    // Insert bill record
    public boolean insertBill(String month, int units,
                              double totalCharges, int rebate,
                              double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("month", month);
        values.put("units", units);
        values.put("totalCharges", totalCharges);
        values.put("rebate", rebate);
        values.put("finalCost", finalCost);

        long result = db.insert(TABLE_BILLS, null, values);

        return result != -1;
    }

    // Get all bill records
    public Cursor getAllBills() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM " + TABLE_BILLS,
                null
        );
    }

    // Get one bill record by ID
    public Cursor getBillById(int id) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM " + TABLE_BILLS + " WHERE id=?",
                new String[]{String.valueOf(id)}
        );
    }

    // Update bill record
    public boolean updateBill(int id, String month, int units,
                              double totalCharges, int rebate,
                              double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("month", month);
        values.put("units", units);
        values.put("totalCharges", totalCharges);
        values.put("rebate", rebate);
        values.put("finalCost", finalCost);

        int result = db.update(
                TABLE_BILLS,
                values,
                "id=?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }

    // Delete bill record
    public boolean deleteBill(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                TABLE_BILLS,
                "id=?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }
}
