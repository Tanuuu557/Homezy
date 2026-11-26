package com.example.homezyapp

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class PropertyDetailsActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PROPERTY_ID = "property_id"

        // Until buyer login is linked to requests, every request is saved under this name
        const val BUYER_NAME = "Buyer"

        fun newIntent(context: Context, propertyId: String): Intent =
            Intent(context, PropertyDetailsActivity::class.java)
                .putExtra(EXTRA_PROPERTY_ID, propertyId)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_property_details)

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }

        val propertyId = intent.getStringExtra(EXTRA_PROPERTY_ID) ?: ""

        lifecycleScope.launch {
            val property = AppDatabase.getInstance(this@PropertyDetailsActivity)
                .propertyDao()
                .findById(propertyId)

            if (property == null) {
                Toast.makeText(this@PropertyDetailsActivity, "Property not found", Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }

            bindProperty(property)
            setupActions(property)
        }
    }

    private fun bindProperty(property: Property) {
        findViewById<ImageView>(R.id.ivPropertyImage).setImageResource(property.imageRes)
        findViewById<TextView>(R.id.tvPropertyPrice).text = property.price
        findViewById<TextView>(R.id.tvPhotoCount).text = "1 photo"
        findViewById<TextView>(R.id.tvPropertyTitle).text = property.title
        findViewById<TextView>(R.id.tvPropertyAddress).text = property.address
        findViewById<TextView>(R.id.tvPropertyFeatures).text =
            "${property.beds} beds   ${property.baths} baths   ${property.area} sq ft"
        findViewById<TextView>(R.id.tvPropertyDescription).text = property.description
        findViewById<TextView>(R.id.tvOwnerName).text = "Seller name"

        buildAmenities(property.amenities)
    }

    private fun setupActions(property: Property) {
        // Share sends the listing text to any app
        findViewById<View>(R.id.btnShare).setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "${property.title} - ${property.price}\n${property.address}")
            }
            startActivity(Intent.createChooser(shareIntent, "Share property"))
        }

        // Heart saves this property to the shared favourites list
        Favorites.bindHeart(this, findViewById<TextView>(R.id.btnFavorite), property.id)

        findViewById<View>(R.id.btnContact).setOnClickListener {
            startActivity(ContactOwnerActivity.newIntent(this, property.id))
        }

        findViewById<View>(R.id.btnScheduleVisit).setOnClickListener {
            pickVisitSlot(property)
        }
    }

    // Step 1: choose a date. Step 2: choose a time. Then save the request.
    private fun pickVisitSlot(property: Property) {
        val dates = upcomingDates(5)
        val times = listOf("10:00 AM", "12:00 PM", "4:00 PM", "6:00 PM")
        var dateIndex = 0
        var timeIndex = 0

        AlertDialog.Builder(this)
            .setTitle("Choose a date")
            .setSingleChoiceItems(dates.toTypedArray(), 0) { _, which -> dateIndex = which }
            .setPositiveButton("Next") { _, _ ->
                AlertDialog.Builder(this)
                    .setTitle("Choose a time")
                    .setSingleChoiceItems(times.toTypedArray(), 0) { _, which -> timeIndex = which }
                    .setPositiveButton("Confirm") { _, _ ->
                        saveVisit(property, dates[dateIndex], times[timeIndex])
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun saveVisit(property: Property, date: String, time: String) {
        lifecycleScope.launch {
            AppDatabase.getInstance(this@PropertyDetailsActivity)
                .requestDao()
                .addVisit(property.id, BUYER_NAME, date, time)
            Toast.makeText(this@PropertyDetailsActivity, "Visit request sent", Toast.LENGTH_SHORT).show()
        }
    }

    private fun upcomingDates(count: Int): List<String> {
        val format = SimpleDateFormat("EEE d MMM", Locale.ENGLISH)
        val today = Calendar.getInstance()
        return (1..count).map { offset ->
            val day = today.clone() as Calendar
            day.add(Calendar.DAY_OF_YEAR, offset)
            format.format(day.time)
        }
    }

    private fun buildAmenities(items: List<String>) {
        val row = findViewById<LinearLayout>(R.id.layoutAmenities)
        row.removeAllViews()

        items.forEachIndexed { index, name ->
            val chip = TextView(this).apply {
                text = name
                setTextColor(Color.WHITE)
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
                setBackgroundResource(R.drawable.bg_home_tile)
                setPadding(dp(13), 0, dp(13), 0)
            }
            val params = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34))
            if (index > 0) params.marginStart = dp(8)
            row.addView(chip, params)
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}