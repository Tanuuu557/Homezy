package com.example.homezyapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class OwnerDashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_owner_dashboard)

        findViewById<View>(R.id.btnOwnerProfile).setOnClickListener {
            showToast("Owner profile coming soon")
        }

        findViewById<View>(R.id.btnAddProperty).setOnClickListener {
            startActivity(Intent(this, ListPropertyActivity::class.java))
        }

        findViewById<View>(R.id.btnMyListings).setOnClickListener {
            startActivity(Intent(this, MyPropertiesActivity::class.java))
        }

        findViewById<View>(R.id.visit1).setOnClickListener {
            showToast("Visit details coming soon")
        }
        findViewById<View>(R.id.visit2).setOnClickListener {
            showToast("Visit details coming soon")
        }

        // Owner bottom navigation
        findViewById<View>(R.id.navDashboard).setOnClickListener {
            showToast("You are on the dashboard")
        }
        findViewById<View>(R.id.navListings).setOnClickListener {
            startActivity(Intent(this, MyPropertiesActivity::class.java))
        }
        findViewById<View>(R.id.navOwnerEnquiries).setOnClickListener {
            startActivity(Intent(this, BuyerEnquiriesActivity::class.java))
        }
        findViewById<View>(R.id.navVisits).setOnClickListener {
            showToast("Visits coming soon")
        }
        findViewById<View>(R.id.navOwnerProfile).setOnClickListener {
            showToast("Owner profile coming soon")
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}