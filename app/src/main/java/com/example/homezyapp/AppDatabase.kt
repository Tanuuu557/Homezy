package com.example.homezyapp

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AppDatabase private constructor(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        createUsersTable(db)
        createPropertiesTable(db)
        seedProperties(db)
        createEnquiriesTable(db)
        createVisitsTable(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            createUsersTable(db)
            createPropertiesTable(db)
            seedProperties(db)
        }
        if (oldVersion < 3) {
            createEnquiriesTable(db)
            createVisitsTable(db)
        }
    }

    fun userDao(): UserDao = UserDao(writableDatabase)

    fun propertyDao(): PropertyDao = PropertyDao(writableDatabase)

    fun requestDao(): RequestDao = RequestDao(writableDatabase)

    private fun createUsersTable(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS $TABLE_USERS (" +
                    "$COL_EMAIL TEXT PRIMARY KEY NOT NULL, " +
                    "$COL_FULL_NAME TEXT NOT NULL, " +
                    "$COL_PASSWORD TEXT NOT NULL, " +
                    "$COL_ROLE TEXT NOT NULL)"
        )
    }

    private fun createPropertiesTable(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS $TABLE_PROPERTIES (" +
                    "$PROP_ID TEXT PRIMARY KEY NOT NULL, " +
                    "$PROP_PRICE TEXT NOT NULL, " +
                    "$PROP_TITLE TEXT NOT NULL, " +
                    "$PROP_ADDRESS TEXT NOT NULL, " +
                    "$PROP_BEDS INTEGER NOT NULL, " +
                    "$PROP_BATHS INTEGER NOT NULL, " +
                    "$PROP_AREA TEXT NOT NULL, " +
                    "$PROP_DESCRIPTION TEXT NOT NULL, " +
                    "$PROP_AMENITIES TEXT NOT NULL, " +
                    "$PROP_IMAGE INTEGER NOT NULL)"
        )
    }

    private fun createEnquiriesTable(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS $TABLE_ENQUIRIES (" +
                    "$ENQ_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "$ENQ_PROPERTY TEXT NOT NULL, " +
                    "$ENQ_BUYER TEXT NOT NULL, " +
                    "$ENQ_MESSAGE TEXT NOT NULL, " +
                    "$ENQ_CREATED INTEGER NOT NULL)"
        )
    }

    private fun createVisitsTable(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS $TABLE_VISITS (" +
                    "$VIS_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "$VIS_PROPERTY TEXT NOT NULL, " +
                    "$VIS_BUYER TEXT NOT NULL, " +
                    "$VIS_DATE TEXT NOT NULL, " +
                    "$VIS_TIME TEXT NOT NULL, " +
                    "$VIS_STATUS TEXT NOT NULL)"
        )
    }

    // Copies the sample properties into the table. Rows that already exist are skipped.
    private fun seedProperties(db: SQLiteDatabase) {
        PropertyCatalog.all.forEach { p ->
            val values = ContentValues().apply {
                put(PROP_ID, p.id)
                put(PROP_PRICE, p.price)
                put(PROP_TITLE, p.title)
                put(PROP_ADDRESS, p.address)
                put(PROP_BEDS, p.beds)
                put(PROP_BATHS, p.baths)
                put(PROP_AREA, p.area)
                put(PROP_DESCRIPTION, p.description)
                put(PROP_AMENITIES, p.amenities.joinToString(","))
                put(PROP_IMAGE, p.imageRes)
            }
            db.insertWithOnConflict(TABLE_PROPERTIES, null, values, SQLiteDatabase.CONFLICT_IGNORE)
        }
    }

    companion object {
        const val DB_NAME = "homezy.db"
        const val DB_VERSION = 3

        // Users table
        const val TABLE_USERS = "users"
        const val COL_EMAIL = "email"
        const val COL_FULL_NAME = "fullName"
        const val COL_PASSWORD = "password"
        const val COL_ROLE = "role"

        // Properties table
        const val TABLE_PROPERTIES = "properties"
        const val PROP_ID = "id"
        const val PROP_PRICE = "price"
        const val PROP_TITLE = "title"
        const val PROP_ADDRESS = "address"
        const val PROP_BEDS = "beds"
        const val PROP_BATHS = "baths"
        const val PROP_AREA = "area"
        const val PROP_DESCRIPTION = "description"
        const val PROP_AMENITIES = "amenities"
        const val PROP_IMAGE = "imageRes"

        // Enquiries table (buyer messages to the seller)
        const val TABLE_ENQUIRIES = "enquiries"
        const val ENQ_ID = "id"
        const val ENQ_PROPERTY = "propertyId"
        const val ENQ_BUYER = "buyerName"
        const val ENQ_MESSAGE = "message"
        const val ENQ_CREATED = "createdAt"

        // Visits table (visit requests from buyers)
        const val TABLE_VISITS = "visits"
        const val VIS_ID = "id"
        const val VIS_PROPERTY = "propertyId"
        const val VIS_BUYER = "buyerName"
        const val VIS_DATE = "visitDate"
        const val VIS_TIME = "visitTime"
        const val VIS_STATUS = "status"

        const val STATUS_PENDING = "PENDING"
        const val STATUS_ACCEPTED = "ACCEPTED"
        const val STATUS_REJECTED = "REJECTED"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AppDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}