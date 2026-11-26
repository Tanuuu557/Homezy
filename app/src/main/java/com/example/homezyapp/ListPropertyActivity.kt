package com.example.homezyapp

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ListPropertyActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_list_property)

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }

        // Sell / Rent: one at a time
        val listingChips = listOf<TextView>(
            findViewById(R.id.chipSell),
            findViewById(R.id.chipRent)
        )
        listingChips.forEach { chip ->
            chip.setOnClickListener { selectOnly(chip, listingChips) }
        }

        // Flat / House / Villa / Plot: one at a time
        val typeChips = listOf<TextView>(
            findViewById(R.id.chipFlat),
            findViewById(R.id.chipHouse),
            findViewById(R.id.chipVilla),
            findViewById(R.id.chipPlot)
        )
        typeChips.forEach { chip ->
            chip.setOnClickListener { selectOnly(chip, typeChips) }
        }

        // Amenities: several can be selected
        val amenityChips = listOf<TextView>(
            findViewById(R.id.chipParking),
            findViewById(R.id.chipLift),
            findViewById(R.id.chipGym),
            findViewById(R.id.chipGarden)
        )
        amenityChips.forEach { chip ->
            chip.setOnClickListener {
                chip.isSelected = !chip.isSelected
                setChipSelected(chip, chip.isSelected)
            }
        }

        findViewById<View>(R.id.btnUploadImages).setOnClickListener {
            startActivity(Intent(this, PropertyPhotosActivity::class.java))
        }

        val etPrice = findViewById<EditText>(R.id.etPropertyPrice)
        val etAddress = findViewById<EditText>(R.id.etPropertyAddress)
        val etBeds = findViewById<EditText>(R.id.etBeds)
        val etBaths = findViewById<EditText>(R.id.etBaths)
        val etArea = findViewById<EditText>(R.id.etArea)

        findViewById<View>(R.id.btnSubmitProperty).setOnClickListener {
            val fields = listOf(etPrice, etAddress, etBeds, etBaths, etArea)
            if (fields.any { it.text.toString().trim().isEmpty() }) {
                showToast("Please fill in all property details")
                return@setOnClickListener
            }
            showToast("Property submitted for review")
            finish()
        }
    }

    private fun selectOnly(chosen: TextView, group: List<TextView>) {
        group.forEach { setChipSelected(it, it == chosen) }
    }

    private fun setChipSelected(chip: TextView, selected: Boolean) {
        chip.setBackgroundResource(if (selected) R.drawable.bg_sort_selected else R.drawable.bg_sort_chip)
        chip.setTextColor(if (selected) Color.parseColor("#171819") else Color.WHITE)
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}