package com.example.homezyapp

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        findViewById<View>(R.id.rowSavedHomes).setOnClickListener {
            showToast("Saved homes coming soon")
        }

        findViewById<View>(R.id.rowScheduledVisits).setOnClickListener {
            showToast("Scheduled visits coming soon")
        }

        findViewById<View>(R.id.rowEnquiries).setOnClickListener {
            showToast("Enquiries coming soon")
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

        // Bottom navigation
        findViewById<View>(R.id.navHome).setOnClickListener { finish() }
        findViewById<View>(R.id.navSearch).setOnClickListener {
            showToast("Search coming soon")
        }
        findViewById<View>(R.id.navSaved).setOnClickListener {
            showToast("Saved homes coming soon")
        }
        findViewById<View>(R.id.navMap).setOnClickListener {
            startActivity(Intent(this, MapActivity::class.java))
        }
        // navProfile: already on this screen
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}