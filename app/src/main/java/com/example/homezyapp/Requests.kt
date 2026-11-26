package com.example.homezyapp

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class Enquiry(
    val id: Long,
    val propertyId: String,
    val buyerName: String,
    val message: String,
    val createdAt: Long
)

data class Visit(
    val id: Long,
    val propertyId: String,
    val buyerName: String,
    val date: String,
    val time: String,
    val status: String
)

class RequestDao(private val db: SQLiteDatabase) {

    // Buyer sends an enquiry about a property
    suspend fun addEnquiry(propertyId: String, buyerName: String, message: String): Long =
        withContext(Dispatchers.IO) {
            val values = ContentValues().apply {
                put(AppDatabase.ENQ_PROPERTY, propertyId)
                put(AppDatabase.ENQ_BUYER, buyerName)
                put(AppDatabase.ENQ_MESSAGE, message)
                put(AppDatabase.ENQ_CREATED, System.currentTimeMillis())
            }
            db.insertOrThrow(AppDatabase.TABLE_ENQUIRIES, null, values)
        }

    // Owner reads all enquiries, newest first
    suspend fun enquiries(): List<Enquiry> = withContext(Dispatchers.IO) {
        db.query(
            AppDatabase.TABLE_ENQUIRIES,
            null, null, null, null, null,
            "${AppDatabase.ENQ_CREATED} DESC"
        ).use { cursor ->
            val list = mutableListOf<Enquiry>()
            while (cursor.moveToNext()) list.add(readEnquiry(cursor))
            list
        }
    }

    // Buyer requests a visit. Status starts as PENDING.
    suspend fun addVisit(propertyId: String, buyerName: String, date: String, time: String): Long =
        withContext(Dispatchers.IO) {
            val values = ContentValues().apply {
                put(AppDatabase.VIS_PROPERTY, propertyId)
                put(AppDatabase.VIS_BUYER, buyerName)
                put(AppDatabase.VIS_DATE, date)
                put(AppDatabase.VIS_TIME, time)
                put(AppDatabase.VIS_STATUS, AppDatabase.STATUS_PENDING)
            }
            db.insertOrThrow(AppDatabase.TABLE_VISITS, null, values)
        }

    // Owner reads all visit requests, newest first
    suspend fun visits(): List<Visit> = withContext(Dispatchers.IO) {
        db.query(
            AppDatabase.TABLE_VISITS,
            null, null, null, null, null,
            "${AppDatabase.VIS_ID} DESC"
        ).use { cursor ->
            val list = mutableListOf<Visit>()
            while (cursor.moveToNext()) list.add(readVisit(cursor))
            list
        }
    }

    // Owner accepts or rejects a visit
    suspend fun setVisitStatus(id: Long, status: String): Int = withContext(Dispatchers.IO) {
        db.update(
            AppDatabase.TABLE_VISITS,
            ContentValues().apply { put(AppDatabase.VIS_STATUS, status) },
            "${AppDatabase.VIS_ID} = ?",
            arrayOf(id.toString())
        )
    }

    private fun readEnquiry(c: Cursor): Enquiry = Enquiry(
        id = c.getLong(c.getColumnIndexOrThrow(AppDatabase.ENQ_ID)),
        propertyId = c.getString(c.getColumnIndexOrThrow(AppDatabase.ENQ_PROPERTY)),
        buyerName = c.getString(c.getColumnIndexOrThrow(AppDatabase.ENQ_BUYER)),
        message = c.getString(c.getColumnIndexOrThrow(AppDatabase.ENQ_MESSAGE)),
        createdAt = c.getLong(c.getColumnIndexOrThrow(AppDatabase.ENQ_CREATED))
    )

    private fun readVisit(c: Cursor): Visit = Visit(
        id = c.getLong(c.getColumnIndexOrThrow(AppDatabase.VIS_ID)),
        propertyId = c.getString(c.getColumnIndexOrThrow(AppDatabase.VIS_PROPERTY)),
        buyerName = c.getString(c.getColumnIndexOrThrow(AppDatabase.VIS_BUYER)),
        date = c.getString(c.getColumnIndexOrThrow(AppDatabase.VIS_DATE)),
        time = c.getString(c.getColumnIndexOrThrow(AppDatabase.VIS_TIME)),
        status = c.getString(c.getColumnIndexOrThrow(AppDatabase.VIS_STATUS))
    )
}