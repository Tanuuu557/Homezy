package com.example.homezyapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class BuyerEnquiriesActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        startActivity(OwnerRequestsActivity.newIntent(this, OwnerRequestsActivity.TAB_ENQUIRIES))
        finish()
    }
}