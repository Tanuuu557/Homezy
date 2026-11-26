package com.example.homezyapp

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class HomesForSaleActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_homes_for_sale)

        // Back and filter
        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<View>(R.id.btnFilter).setOnClickListener {
            startActivity(Intent(this, SearchFilterActivity::class.java))
        }

        // Sort chips: only one selected at a time
        val sortChips = listOf<TextView>(
            findViewById(R.id.chipRelevance),
            findViewById(R.id.chipPrice),
            findViewById(R.id.chipNewest)
        )
        sortChips.forEach { chip ->
            chip.setOnClickListener { selectSort(chip, sortChips) }
        }

        // Heart buttons save to the shared favourites list
        Favorites.bindHeart(this, findViewById<TextView>(R.id.btnFavorite1), "p1")
        Favorites.bindHeart(this, findViewById<TextView>(R.id.btnFavorite2), "p2")

        // Each card opens its own property
        findViewById<View>(R.id.propertyCard1).setOnClickListener {
            startActivity(PropertyDetailsActivity.newIntent(this, "p1"))
        }
        findViewById<View>(R.id.propertyCard2).setOnClickListener {
            startActivity(PropertyDetailsActivity.newIntent(this, "p2"))
        }

        // Bottom navigation
        BottomNav.buyer(this, "search")

        loadImagesFromDatabase()
    }

    // Shows each card's photo from the properties table
    private fun loadImagesFromDatabase() {
        lifecycleScope.launch {
            val dao = AppDatabase.getInstance(this@HomesForSaleActivity).propertyDao()

            dao.findById("p1")?.let { p ->
                findViewById<ImageView>(R.id.ivProperty1).setImageResource(p.imageRes)
            }
            dao.findById("p2")?.let { p ->
                findViewById<ImageView>(R.id.ivProperty2).setImageResource(p.imageRes)
            }
        }
    }

    private fun selectSort(chosen: TextView, group: List<TextView>) {
        group.forEach { chip ->
            val selected = chip == chosen
            chip.setBackgroundResource(
                if (selected) R.drawable.bg_sort_selected else R.drawable.bg_sort_chip
            )
            chip.setTextColor(if (selected) Color.parseColor("#171819") else Color.WHITE)
        }
        Toast.makeText(this, "Sorted by ${chosen.text}", Toast.LENGTH_SHORT).show()
    }
}