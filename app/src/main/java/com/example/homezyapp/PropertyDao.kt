package com.example.homezyapp

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PropertyDao(private val db: SQLiteDatabase) {

    // READ: all properties
    suspend fun getAll(): List<Property> = withContext(Dispatchers.IO) {
        db.query(
            AppDatabase.TABLE_PROPERTIES,
            null, null, null, null, null,
            "${AppDatabase.PROP_ID} ASC"
        ).use { cursor ->
            val list = mutableListOf<Property>()
            while (cursor.moveToNext()) {
                list.add(readRow(cursor))
            }
            list
        }
    }

    // READ: one property by ID
    suspend fun findById(id: String): Property? = withContext(Dispatchers.IO) {
        db.query(
            AppDatabase.TABLE_PROPERTIES,
            null,
            "${AppDatabase.PROP_ID} = ?",
            arrayOf(id),
            null, null, null, "1"
        ).use { cursor ->
            if (cursor.moveToFirst()) readRow(cursor) else null
        }
    }

    // CREATE: add a new listing. Returns false if the ID already exists.
    suspend fun insert(property: Property): Boolean = withContext(Dispatchers.IO) {
        val result = db.insertWithOnConflict(
            AppDatabase.TABLE_PROPERTIES,
            null,
            toValues(property),
            SQLiteDatabase.CONFLICT_IGNORE
        )
        result != -1L
    }

    // UPDATE: change the details of an existing listing. Returns the number of rows changed.
    suspend fun update(property: Property): Int = withContext(Dispatchers.IO) {
        db.update(
            AppDatabase.TABLE_PROPERTIES,
            toValues(property),
            "${AppDatabase.PROP_ID} = ?",
            arrayOf(property.id)
        )
    }

    // DELETE: remove a listing. Returns the number of rows deleted.
    suspend fun delete(id: String): Int = withContext(Dispatchers.IO) {
        db.delete(
            AppDatabase.TABLE_PROPERTIES,
            "${AppDatabase.PROP_ID} = ?",
            arrayOf(id)
        )
    }

    private fun toValues(p: Property): ContentValues = ContentValues().apply {
        put(AppDatabase.PROP_ID, p.id)
        put(AppDatabase.PROP_PRICE, p.price)
        put(AppDatabase.PROP_TITLE, p.title)
        put(AppDatabase.PROP_ADDRESS, p.address)
        put(AppDatabase.PROP_BEDS, p.beds)
        put(AppDatabase.PROP_BATHS, p.baths)
        put(AppDatabase.PROP_AREA, p.area)
        put(AppDatabase.PROP_DESCRIPTION, p.description)
        put(AppDatabase.PROP_AMENITIES, p.amenities.joinToString(","))
        put(AppDatabase.PROP_IMAGE, p.imageRes)
    }

    private fun readRow(c: Cursor): Property {
        fun text(column: String): String = c.getString(c.getColumnIndexOrThrow(column))
        fun number(column: String): Int = c.getInt(c.getColumnIndexOrThrow(column))

        return Property(
            id = text(AppDatabase.PROP_ID),
            price = text(AppDatabase.PROP_PRICE),
            title = text(AppDatabase.PROP_TITLE),
            address = text(AppDatabase.PROP_ADDRESS),
            beds = number(AppDatabase.PROP_BEDS),
            baths = number(AppDatabase.PROP_BATHS),
            area = text(AppDatabase.PROP_AREA),
            description = text(AppDatabase.PROP_DESCRIPTION),
            amenities = text(AppDatabase.PROP_AMENITIES)
                .split(",")
                .filter { it.isNotBlank() },
            imageRes = number(AppDatabase.PROP_IMAGE)
        )
    }
}