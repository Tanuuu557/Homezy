package com.example.homezyapp

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MyPropertiesActivity : AppCompatActivity() {

    // Database IDs for the three cards, in the same order as the layout (top to bottom)
    private val propertyIds = listOf("p1", "p2", "p3")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_properties)

        val cards = listOf<View>(
            findViewById(R.id.cardProperty1),
            findViewById(R.id.cardProperty2),
            findViewById(R.id.cardProperty3)
        )
        val editButtons = listOf<View>(
            findViewById(R.id.btnEdit1),
            findViewById(R.id.btnEdit2),
            findViewById(R.id.btnEdit3)
        )
        val soldButtons = listOf<View>(
            findViewById(R.id.btnSold1),
            findViewById(R.id.btnSold2),
            findViewById(R.id.btnSold3)
        )
        val pauseButtons = listOf<TextView>(
            findViewById(R.id.btnPause1),
            findViewById(R.id.btnPause2),
            findViewById(R.id.btnPause3)
        )
        val removeButtons = listOf<View>(
            findViewById(R.id.btnRemove1),
            findViewById(R.id.btnRemove2),
            findViewById(R.id.btnRemove3)
        )

        cards.indices.forEach { i ->
            // Edit: opens the edit screen for this listing (UPDATE)
            editButtons[i].setOnClickListener {
                startActivity(EditPropertyActivity.newIntent(this, propertyIds[i]))
            }

            soldButtons[i].setOnClickListener {
                showToast("Marked as sold")
            }

            pauseButtons[i].setOnClickListener {
                val isPaused = pauseButtons[i].text == "Resume"
                pauseButtons[i].text = if (isPaused) "Pause" else "Resume"
                showToast(if (isPaused) "Listing is live again" else "Listing paused")
            }

            // Remove: deletes the listing from the database (DELETE)
            removeButtons[i].setOnClickListener {
                AlertDialog.Builder(this)
                    .setTitle("Remove listing?")
                    .setMessage("This will delete the listing from the database. This cannot be undone.")
                    .setPositiveButton("Remove") { _, _ ->
                        lifecycleScope.launch {
                            val deleted = AppDatabase.getInstance(this@MyPropertiesActivity)
                                .propertyDao()
                                .delete(propertyIds[i])

                            if (deleted > 0) {
                                cards[i].visibility = View.GONE
                                showToast("Listing removed")
                            } else {
                                showToast("Listing was already removed")
                            }
                        }
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        }

        // Seller bottom navigation
        findViewById<View>(R.id.navDashboard).setOnClickListener {
            startActivity(Intent(this, OwnerDashboardActivity::class.java))
        }
        // navListings: already on this screen
        findViewById<View>(R.id.navEnquiries).setOnClickListener {
            startActivity(Intent(this, BuyerEnquiriesActivity::class.java))
        }
        findViewById<View>(R.id.navVisits).setOnClickListener {
            startActivity(Intent(this, OwnerVisitsActivity::class.java))
        }
        findViewById<View>(R.id.navProfile).setOnClickListener {
            startActivity(Intent(this, OwnerProfileActivity::class.java))
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}