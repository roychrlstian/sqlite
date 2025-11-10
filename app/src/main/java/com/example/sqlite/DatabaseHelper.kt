package com.example.sqlite

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.core.database.sqlite.transaction // **NEW**: Import for the transaction extension

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_VERSION = 1
        private const val DATABASE_NAME = "UserManager.db"
        private const val TABLE_USERS = "users"
        private const val KEY_ID = "id"
        private const val KEY_USERNAME = "username"
        private const val KEY_EMAIL = "email"
        private const val KEY_PASSWORD = "password"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTable = ("CREATE TABLE " + TABLE_USERS + "("
                + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_USERNAME + " TEXT UNIQUE,"
                + KEY_EMAIL + " TEXT UNIQUE,"
                + KEY_PASSWORD + " TEXT" + ")")
        db?.execSQL(createTable)

        // **NEW**: Populate the database with initial data when it's first created.
        populateInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    // **UPDATED FUNCTION**: Uses the recommended KTX transaction extension for cleaner code.
    private fun populateInitialData(db: SQLiteDatabase?) {
        // This is a more concise and safer way to handle transactions.
        // The 'transaction' block automatically handles begin, success, and end.
        db?.transaction {
            for (i in 1..10) {
                val values = ContentValues().apply {
                    put(KEY_USERNAME, "user$i")
                    put(KEY_EMAIL, "user$i@example.com")
                    // In a real app, you MUST hash the password.
                    put(KEY_PASSWORD, "password$i")
                }
                // 'this' inside the block refers to the non-null SQLiteDatabase
                this.insert(TABLE_USERS, null, values)
            }
        }
    }

    // Function to add a user to the database
    fun addUser(username: String, email: String, password: String): Long {
        val db = this.writableDatabase
        val contentValues = ContentValues()
        contentValues.put(KEY_USERNAME, username)
        contentValues.put(KEY_EMAIL, email)
        // In a real app, you MUST hash the password. Storing plain text is insecure.
        contentValues.put(KEY_PASSWORD, password)

        // Using insertWithOnConflict to prevent crashes on duplicate username/email
        val success = db.insertWithOnConflict(TABLE_USERS, null, contentValues, SQLiteDatabase.CONFLICT_IGNORE)
        db.close()
        return success
    }

    // Function to get a user for login
    fun getUser(username: String, password: String): User? {
        val db = this.readableDatabase
        val selectQuery = "SELECT * FROM $TABLE_USERS WHERE $KEY_USERNAME = ? AND $KEY_PASSWORD = ?"
        var cursor: Cursor? = null
        var user: User? = null

        try {
            cursor = db.rawQuery(selectQuery, arrayOf(username, password))
            if (cursor.moveToFirst()) {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_ID))
                val foundUsername = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USERNAME))
                val foundEmail = cursor.getString(cursor.getColumnIndexOrThrow(KEY_EMAIL))
                val foundPassword = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PASSWORD))
                user = User(id, foundUsername, foundEmail, foundPassword)
            }
        } finally {
            cursor?.close()
            db.close()
        }
        return user
    }

    // You will need this function for the DataActivity later
    fun getAllUsers(): List<User> {
        val userList = mutableListOf<User>()
        val selectQuery = "SELECT * FROM $TABLE_USERS"
        val db = this.readableDatabase
        val cursor: Cursor? = db.rawQuery(selectQuery, null)

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    val id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_ID))
                    val username = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USERNAME))
                    val email = cursor.getString(cursor.getColumnIndexOrThrow(KEY_EMAIL))
                    val password = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PASSWORD))
                    val user = User(id, username, email, password)
                    userList.add(user)
                } while (cursor.moveToNext())
            }
        }
        cursor?.close()
        db.close()
        return userList
    }
}
