package com.example.monthlyexpensetracker.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class ExpenseDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "expense_database"
        private const val DATABASE_VERSION = 1

        private const val TABLE_EXPENSE = "expenses"

        private const val COLUMN_ID = "id"
        private const val COLUMN_TITLE = "title"
        private const val COLUMN_CATEGORY = "category"
        private const val COLUMN_AMOUNT = "amount"
        private const val COLUMN_DATE = "date"
        private const val COLUMN_NOTE = "note"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = """
            CREATE TABLE $TABLE_EXPENSE (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_TITLE TEXT NOT NULL,
                $COLUMN_CATEGORY TEXT NOT NULL,
                $COLUMN_AMOUNT INTEGER NOT NULL,
                $COLUMN_DATE TEXT NOT NULL,
                $COLUMN_NOTE TEXT
            )
        """.trimIndent()

        db.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_EXPENSE")
        onCreate(db)
    }

    fun insertExpense(
        title: String,
        category: String,
        amount: Long,
        date: String,
        note: String
    ): Boolean {
        val db = writableDatabase

        val values = ContentValues().apply {
            put(COLUMN_TITLE, title)
            put(COLUMN_CATEGORY, category)
            put(COLUMN_AMOUNT, amount)
            put(COLUMN_DATE, date)
            put(COLUMN_NOTE, note)
        }

        val result = db.insert(TABLE_EXPENSE, null, values)
        db.close()

        return result != -1L
    }

    fun getAllExpenses(): List<Expense> {
        val expenseList = mutableListOf<Expense>()
        val db = readableDatabase

        val query = "SELECT * FROM $TABLE_EXPENSE ORDER BY $COLUMN_ID DESC"
        val cursor = db.rawQuery(query, null)

        if (cursor.moveToFirst()) {
            do {
                val expense = Expense(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
                    category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)),
                    amount = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_AMOUNT)),
                    date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)),
                    note = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE))
                )

                expenseList.add(expense)
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()

        return expenseList
    }
    fun getTotalAmount(): Long {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT SUM($COLUMN_AMOUNT) FROM $TABLE_EXPENSE",
            null
        )

        var total = 0L

        if (cursor.moveToFirst()) {
            total = cursor.getLong(0)
        }

        cursor.close()
        db.close()

        return total
    }

    fun getExpenseCount(): Int {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT COUNT(*) FROM $TABLE_EXPENSE",
            null
        )

        var count = 0

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0)
        }

        cursor.close()
        db.close()

        return count
    }

    fun getCategoryTotals(): Map<String, Long> {
        val categoryMap = mutableMapOf<String, Long>()
        val db = readableDatabase

        val query = """
        SELECT $COLUMN_CATEGORY, SUM($COLUMN_AMOUNT)
        FROM $TABLE_EXPENSE
        GROUP BY $COLUMN_CATEGORY
        ORDER BY SUM($COLUMN_AMOUNT) DESC
    """.trimIndent()

        val cursor = db.rawQuery(query, null)

        if (cursor.moveToFirst()) {
            do {
                val category = cursor.getString(0)
                val total = cursor.getLong(1)
                categoryMap[category] = total
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()

        return categoryMap
    }

    fun getLatestExpenses(limit: Int): List<Expense> {
        val expenseList = mutableListOf<Expense>()
        val db = readableDatabase

        val query = "SELECT * FROM $TABLE_EXPENSE ORDER BY $COLUMN_ID DESC LIMIT ?"
        val cursor = db.rawQuery(query, arrayOf(limit.toString()))

        if (cursor.moveToFirst()) {
            do {
                val expense = Expense(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
                    category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)),
                    amount = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_AMOUNT)),
                    date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)),
                    note = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE))
                )

                expenseList.add(expense)
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()

        return expenseList
    }
}