package com.example.homezyapp

import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class ProfileVerificationActivity : AppCompatActivity() {

    private var pickingIdentity = true
    private var identityUri: Uri? = null
    private var ownershipUri: Uri? = null

    private val pickDocument = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            if (pickingIdentity) {
                identityUri = uri
                showToast("Identity proof selected")
            } else {
                ownershipUri = uri
                showToast("Ownership document selected")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile_verification)

        val etFullName = findViewById<EditText>(R.id.etFullName)
        val etPhone = findViewById<EditText>(R.id.etPhoneNumber)
        val etEmail = findViewById<EditText>(R.id.etEmailAddress)

        // Document upload cards: pick any file (image or PDF)
        findViewById<View>(R.id.btnIdentityProof).setOnClickListener {
            pickingIdentity = true
            pickDocument.launch("*/*")
        }
        findViewById<View>(R.id.btnOwnershipDocument).setOnClickListener {
            pickingIdentity = false
            pickDocument.launch("*/*")
        }

        findViewById<View>(R.id.btnSubmitVerification).setOnClickListener {
            val name = etFullName.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val email = etEmail.text.toString().trim()

            if (name.isEmpty()) {
                etFullName.error = "Enter your full name"
                etFullName.requestFocus()
                return@setOnClickListener
            }
            if (phone.length < 10) {
                etPhone.error = "Enter a valid phone number"
                etPhone.requestFocus()
                return@setOnClickListener
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.error = "Enter a valid email address"
                etEmail.requestFocus()
                return@setOnClickListener
            }
            if (identityUri == null) {
                showToast("Upload your identity proof")
                return@setOnClickListener
            }
            if (ownershipUri == null) {
                showToast("Upload your ownership document")
                return@setOnClickListener
            }

            showToast("Verification submitted for review")
            finish()
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}