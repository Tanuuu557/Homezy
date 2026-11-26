package com.example.homezyapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class ContactOwnerActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PROPERTY_ID = "property_id"

        fun newIntent(context: Context, propertyId: String): Intent =
            Intent(context, ContactOwnerActivity::class.java)
                .putExtra(EXTRA_PROPERTY_ID, propertyId)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contact_owner)

        val propertyId = intent.getStringExtra(EXTRA_PROPERTY_ID) ?: ""
        val etMessage = findViewById<EditText>(R.id.etEnquiryMessage)

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }

        findViewById<View>(R.id.btnCall).setOnClickListener {
            startActivity(Intent(Intent.ACTION_DIAL))
        }

        findViewById<View>(R.id.btnMessage).setOnClickListener {
            Toast.makeText(this, "Write your enquiry below and tap Send", Toast.LENGTH_SHORT).show()
        }

        findViewById<View>(R.id.btnSendEnquiry).setOnClickListener {
            val message = etMessage.text.toString().trim()
            if (message.isEmpty()) {
                etMessage.error = "Write your enquiry first"
                etMessage.requestFocus()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                AppDatabase.getInstance(this@ContactOwnerActivity)
                    .requestDao()
                    .addEnquiry(propertyId, PropertyDetailsActivity.BUYER_NAME, message)

                Toast.makeText(this@ContactOwnerActivity, "Enquiry sent to seller", Toast.LENGTH_SHORT).show()
                etMessage.setText("")
            }
        }
    }
}