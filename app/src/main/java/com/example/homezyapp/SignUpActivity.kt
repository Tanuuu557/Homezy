package com.example.homezyapp

import android.content.Intent
import android.database.sqlite.SQLiteConstraintException
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.toColorInt
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class SignUpActivity : AppCompatActivity() {

    companion object {
        // Values stored in the database. Sellers are stored as "OWNER" to match LoginActivity.
        const val ROLE_BUYER = "BUYER"
        const val ROLE_SELLER = "OWNER"
        const val EXTRA_ROLE = "role"
    }

    private lateinit var etFullName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnSignUp: Button
    private lateinit var btnGoogle: Button
    private lateinit var tvLogin: TextView
    private lateinit var chipRoleBuyer: TextView
    private lateinit var chipRoleSeller: TextView

    private var selectedRole = ROLE_BUYER

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        etFullName = findViewById(R.id.etFullName)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        btnSignUp = findViewById(R.id.btnSignUp)
        btnGoogle = findViewById(R.id.btnGoogle)
        tvLogin = findViewById(R.id.tvLogin)
        chipRoleBuyer = findViewById(R.id.chipRoleBuyer)
        chipRoleSeller = findViewById(R.id.chipRoleOwner)

        // Use the role chosen on the login screen, if one was passed
        selectRole(intent.getStringExtra(EXTRA_ROLE) ?: ROLE_BUYER)

        chipRoleBuyer.setOnClickListener { selectRole(ROLE_BUYER) }
        chipRoleSeller.setOnClickListener { selectRole(ROLE_SELLER) }

        btnSignUp.setOnClickListener { attemptSignUp() }

        btnGoogle.setOnClickListener {
            Toast.makeText(this, "Google sign-up is not set up yet", Toast.LENGTH_SHORT).show()
        }

        tvLogin.setOnClickListener { finish() }
    }

    private fun selectRole(role: String) {
        selectedRole = role
        setRolePill(chipRoleBuyer, role == ROLE_BUYER)
        setRolePill(chipRoleSeller, role == ROLE_SELLER)
    }

    private fun setRolePill(chip: TextView, selected: Boolean) {
        chip.setBackgroundResource(
            if (selected) R.drawable.bg_pill_selected else R.drawable.bg_pill_unselected
        )
        chip.setTextColor(if (selected) "#171819".toColorInt() else android.graphics.Color.WHITE)
    }

    private fun attemptSignUp() {
        val fullName = etFullName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString()
        val confirmPassword = etConfirmPassword.text.toString()

        if (fullName.isEmpty()) {
            etFullName.error = "Enter your full name"
            etFullName.requestFocus()
            return
        }
        if (email.isEmpty()) {
            etEmail.error = "Enter your email"
            etEmail.requestFocus()
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = "Enter a valid email"
            etEmail.requestFocus()
            return
        }
        if (password.length < 6) {
            etPassword.error = "Password must be at least 6 characters"
            etPassword.requestFocus()
            return
        }
        if (password != confirmPassword) {
            etConfirmPassword.error = "Passwords do not match"
            etConfirmPassword.requestFocus()
            return
        }

        lifecycleScope.launch {
            val dao = AppDatabase.getInstance(this@SignUpActivity).userDao()
            try {
                dao.insert(UserEntity(email, fullName, password, selectedRole))
            } catch (_: SQLiteConstraintException) {
                etEmail.error = "This email is already registered"
                etEmail.requestFocus()
                return@launch
            }

            Toast.makeText(this@SignUpActivity, "Account created", Toast.LENGTH_SHORT).show()

            val target = if (selectedRole == ROLE_SELLER) {
                OwnerDashboardActivity::class.java
            } else {
                HomeActivity::class.java
            }
            startActivity(Intent(this@SignUpActivity, target))
            finish()
        }
    }
}