package com.example.homezyapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class HomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        findViewById<View>(R.id.btnProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        // Search box and filter button both open Search & filter
        findViewById<View>(R.id.btnFilter).setOnClickListener { openSearch() }
        findViewById<EditText>(R.id.etSearchProperty).apply {
            isFocusable = false
            isCursorVisible = false
            setOnClickListener { openSearch() }
        }

        findViewById<View>(R.id.tvSeeAll).setOnClickListener {
            startActivity(Intent(this, HomesForSaleActivity::class.java))
        }

        findViewById<View>(R.id.propertyCard1).setOnClickListener { openProperty("p1") }
        findViewById<View>(R.id.propertyCard2).setOnClickListener { openProperty("p3") }
        findViewById<View>(R.id.recentProperty1).setOnClickListener { openProperty("p5") }
        findViewById<View>(R.id.recentProperty2).setOnClickListener { openProperty("p4") }

        Favorites.bindHeart(this, findViewById<TextView>(R.id.btnFavorite1), "p1")

        BottomNav.buyer(this, "home")
        loadCardImages()
    }

    private fun loadCardImages() {
        lifecycleScope.launch {
            val dao = AppDatabase.getInstance(this@HomeActivity).propertyDao()

            dao.findById("p1")?.let { p ->
                findViewById<ImageView>(R.id.ivProperty1).setImageResource(p.imageRes)
                findViewById<TextView>(R.id.tvPrice1).text = p.price
            }
            dao.findById("p3")?.let { p ->
                findViewById<ImageView>(R.id.ivProperty2).setImageResource(p.imageRes)
            }
            dao.findById("p5")?.let { p ->
                findViewById<ImageView>(R.id.ivRecent1).setImageResource(p.imageRes)
            }
            dao.findById("p4")?.let { p ->
                findViewById<ImageView>(R.id.ivRecent2).setImageResource(p.imageRes)
            }
        }
    }

    private fun openSearch() {
        startActivity(Intent(this, SearchFilterActivity::class.java))
    }

    private fun openProperty(propertyId: String) {
        startActivity(PropertyDetailsActivity.newIntent(this, propertyId))
    }
}