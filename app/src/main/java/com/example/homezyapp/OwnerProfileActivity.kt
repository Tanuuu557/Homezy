package com.example.homezyapp

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class OwnerProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_owner_profile)

        // Menu rows
        findViewById<View>(R.id.rowMyListings).setOnClickListener {
            startActivity(Intent(this, MyPropertiesActivity::class.java))
        }

        findViewById<View>(R.id.rowAnalytics).setOnClickListener {
            startActivity(Intent(this, PropertyAnalyticsActivity::class.java))
        }

        findViewById<View>(R.id.rowVerification).setOnClickListener {
            startActivity(Intent(this, ProfileVerificationActivity::class.java))
        }

        findViewById<View>(R.id.rowSettings).setOnClickListener {
            showToast("Settings coming soon")
        }

        findViewById<View>(R.id.rowHelpSupport).setOnClickListener {
            showToast("Help and support coming soon")
        }

        findViewById<View>(R.id.rowLogout).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Log out?")
                .setMessage("You will need to log in again to access your account.")
                .setPositiveButton("Log out") { _, _ ->
                    val intent = Intent(this, LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        // Seller bottom navigation
        findViewById<View>(R.id.navDashboard).setOnClickListener {
            startActivity(Intent(this, OwnerDashboardActivity::class.java))
        }
        findViewById<View>(R.id.navListings).setOnClickListener {
            startActivity(Intent(this, MyPropertiesActivity::class.java))
        }
        findViewById<View>(R.id.navEnquiries).setOnClickListener {
            startActivity(Intent(this, BuyerEnquiriesActivity::class.java))
        }
        findViewById<View>(R.id.navVisits).setOnClickListener {
            startActivity(Intent(this, OwnerVisitsActivity::class.java))
        }
        // navProfile: already on this screen
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}