package com.example.homezyapp

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity

class PropertyAnalyticsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_property_analytics)

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }
    }
}