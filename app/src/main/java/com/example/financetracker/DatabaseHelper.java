package com.example.financetracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "finance_tracker.db";
    private static final int DATABASE_VERSION = 1;

    // Table 1: transactions
    private static final String TABLE_TRANSACTIONS = "transactions";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_TITLE = "title";
    private static final String COLUMN_AMOUNT = "amount";
    private static final String COLUMN_CATEGORY = "category";
    private static final String COLUMN_TYPE = "type"; // income or expense
    private static final String COLUMN_DATE = "date";
    private static final String COLUMN_NOTE = "note";

    // Table 2: budget
    private static final String TABLE_BUDGET = "budget";
    private static final String COLUMN_BUDGET_ID = "id";
    private static final String COLUMN_BUDGET_AMOUNT = "amount";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create transactions table
        String createTransactionsTable = "CREATE TABLE " + TABLE_TRANSACTIONS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_TITLE + " TEXT, " +
                COLUMN_AMOUNT + " REAL, " +
                COLUMN_CATEGORY + " TEXT, " +
                COLUMN_TYPE + " TEXT, " +
                COLUMN_DATE + " TEXT, " +
                COLUMN_NOTE + " TEXT)";
        db.execSQL(createTransactionsTable);

        // Create budget table
        String createBudgetTable = "CREATE TABLE " + TABLE_BUDGET + " (" +
                COLUMN_BUDGET_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_BUDGET_AMOUNT + " REAL)";
        db.execSQL(createBudgetTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSACTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BUDGET);
        onCreate(db);
    }

    // Method to insert a transaction
    public boolean insertTransaction(String title, double amount, String category, String type, String date, String note) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COLUMN_TITLE, title);
        contentValues.put(COLUMN_AMOUNT, amount);
        contentValues.put(COLUMN_CATEGORY, category);
        contentValues.put(COLUMN_TYPE, type);
        contentValues.put(COLUMN_DATE, date);
        contentValues.put(COLUMN_NOTE, note);

        long result = db.insert(TABLE_TRANSACTIONS, null, contentValues);
        return result != -1;
    }

    // Method to save or update budget
    public boolean saveBudget(double amount) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COLUMN_BUDGET_AMOUNT, amount);

        // We check if budget already exists, if so we update it. If not, we insert it.
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_BUDGET, null);
        if (cursor.getCount() > 0) {
            long result = db.update(TABLE_BUDGET, contentValues, null, null);
            cursor.close();
            return result != -1;
        } else {
            long result = db.insert(TABLE_BUDGET, null, contentValues);
            cursor.close();
            return result != -1;
        }
    }

    // Method to get total income
    public double getTotalIncome() {
        double total = 0;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COLUMN_AMOUNT + ") FROM " + TABLE_TRANSACTIONS + " WHERE " + COLUMN_TYPE + "='income'", null);
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        return total;
    }

    // Method to get total expense
    public double getTotalExpense() {
        double total = 0;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COLUMN_AMOUNT + ") FROM " + TABLE_TRANSACTIONS + " WHERE " + COLUMN_TYPE + "='expense'", null);
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        return total;
    }

    // Method to get total expense for a specific category
    public double getCategoryExpense(String category) {
        double total = 0;
        SQLiteDatabase db = this.getReadableDatabase();
        // SELECT SUM(amount) FROM transactions WHERE type='expense' AND category='category_name'
        Cursor cursor = db.rawQuery("SELECT SUM(" + COLUMN_AMOUNT + ") FROM " + TABLE_TRANSACTIONS + " WHERE " + COLUMN_TYPE + "='expense' AND " + COLUMN_CATEGORY + "=?", new String[]{category});
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        return total;
    }

    // Method to get balance (Income - Expense)
    public double getBalance() {
        return getTotalIncome() - getTotalExpense();
    }

    // Method to get the current budget
    public double getBudget() {
        double amount = 0;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COLUMN_BUDGET_AMOUNT + " FROM " + TABLE_BUDGET, null);
        if (cursor.moveToFirst()) {
            amount = cursor.getDouble(0);
        }
        cursor.close();
        return amount;
    }

    // Method to get all transactions as a list of strings
    public ArrayList<String> getAllTransactions() {
        ArrayList<String> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_TRANSACTIONS + " ORDER BY " + COLUMN_ID + " DESC", null);

        if (cursor.moveToFirst()) {
            do {
                String title = cursor.getString(1);
                double amount = cursor.getDouble(2);
                String type = cursor.getString(4);
                String date = cursor.getString(5);
                list.add(type.toUpperCase() + ": " + title + " - $" + amount + " (" + date + ")");
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }
}
