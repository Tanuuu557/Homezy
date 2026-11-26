package com.example.homezyapp

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UserDao(private val db: SQLiteDatabase) {

    // Throws SQLiteConstraintException if the email already exists
    suspend fun insert(user: UserEntity) {
        withContext(Dispatchers.IO) {
            val values = ContentValues().apply {
                put(AppDatabase.COL_EMAIL, user.email)
                put(AppDatabase.COL_FULL_NAME, user.fullName)
                put(AppDatabase.COL_PASSWORD, user.password)
                put(AppDatabase.COL_ROLE, user.role)
            }
            db.insertOrThrow(AppDatabase.TABLE_USERS, null, values)
        }
    }

    suspend fun findByEmail(email: String): UserEntity? = withContext(Dispatchers.IO) {
        db.query(
            AppDatabase.TABLE_USERS,
            null,
            "${AppDatabase.COL_EMAIL} = ?",
            arrayOf(email),
            null, null, null, "1"
        ).use { cursor: Cursor ->
            if (cursor.moveToFirst()) {
                UserEntity(
                    email = cursor.getString(cursor.getColumnIndexOrThrow(AppDatabase.COL_EMAIL)),
                    fullName = cursor.getString(cursor.getColumnIndexOrThrow(AppDatabase.COL_FULL_NAME)),
                    password = cursor.getString(cursor.getColumnIndexOrThrow(AppDatabase.COL_PASSWORD)),
                    role = cursor.getString(cursor.getColumnIndexOrThrow(AppDatabase.COL_ROLE))
                )
            } else {
                null
            }
        }
    }

    // Returns the number of accounts changed (0 means the email was not found)
    suspend fun updatePassword(email: String, newPassword: String): Int = withContext(Dispatchers.IO) {
        db.update(
            AppDatabase.TABLE_USERS,
            ContentValues().apply { put(AppDatabase.COL_PASSWORD, newPassword) },
            "${AppDatabase.COL_EMAIL} = ?",
            arrayOf(email)
        )
    }
}