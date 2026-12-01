package com.example.myhousebill;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database information
    private static final String DATABASE_NAME =
            "ElectricityBill.db";

    private static final int DATABASE_VERSION = 1;

    // Table information
    private static final String TABLE_NAME =
            "electricity_bills";

    private static final String COL_ID = "id";
    private static final String COL_MONTH = "month";
    private static final String COL_UNITS = "units";
    private static final String COL_TOTAL = "total_charges";
    private static final String COL_REBATE = "rebate";
    private static final String COL_FINAL = "final_cost";

    // Constructor
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Create database table
    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_NAME + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_MONTH + " TEXT, " +
                COL_UNITS + " INTEGER, " +
                COL_TOTAL + " REAL, " +
                COL_REBATE + " REAL, " +
                COL_FINAL + " REAL)";

        db.execSQL(createTable);
    }

    // Upgrade database
    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion,
                          int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // INSERT: Save bill
    public boolean insertBill(Bill bill) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COL_MONTH, bill.getMonth());
        values.put(COL_UNITS, bill.getUnits());
        values.put(COL_TOTAL, bill.getTotalCharges());
        values.put(COL_REBATE, bill.getRebate());
        values.put(COL_FINAL, bill.getFinalCost());

        long result = db.insert(TABLE_NAME, null, values);

        db.close();

        return result != -1;
    }

    // SELECT: Get all bills
    public ArrayList<Bill> getAllBills() {

        ArrayList<Bill> billList = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_NAME +
                        " ORDER BY " + COL_ID + " DESC",
                null
        );

        if (cursor.moveToFirst()) {

            do {

                int id = cursor.getInt(0);
                String month = cursor.getString(1);
                int units = cursor.getInt(2);
                double total = cursor.getDouble(3);
                double rebate = cursor.getDouble(4);
                double finalCost = cursor.getDouble(5);

                Bill bill = new Bill(
                        id,
                        month,
                        units,
                        total,
                        rebate,
                        finalCost
                );

                billList.add(bill);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return billList;
    }

    // SELECT: Get one bill by ID
    public Bill getBillById(int billId) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_NAME,
                null,
                COL_ID + "=?",
                new String[]{String.valueOf(billId)},
                null,
                null,
                null
        );

        Bill bill = null;

        if (cursor.moveToFirst()) {

            bill = new Bill(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getInt(2),
                    cursor.getDouble(3),
                    cursor.getDouble(4),
                    cursor.getDouble(5)
            );
        }

        cursor.close();
        db.close();

        return bill;
    }

    // UPDATE: Edit bill
    public boolean updateBill(Bill bill) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COL_MONTH, bill.getMonth());
        values.put(COL_UNITS, bill.getUnits());
        values.put(COL_TOTAL, bill.getTotalCharges());
        values.put(COL_REBATE, bill.getRebate());
        values.put(COL_FINAL, bill.getFinalCost());

        int result = db.update(
                TABLE_NAME,
                values,
                COL_ID + "=?",
                new String[]{String.valueOf(bill.getId())}
        );

        db.close();

        return result > 0;
    }

    // DELETE: Delete bill
    public boolean deleteBill(int billId) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                TABLE_NAME,
                COL_ID + "=?",
                new String[]{String.valueOf(billId)}
        );

        db.close();

        return result > 0;
    }
}
