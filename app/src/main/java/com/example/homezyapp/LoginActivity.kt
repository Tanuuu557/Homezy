package com.example.homezyapp

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.InputType
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.toColorInt
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    companion object {
        // Password stored for accounts created with Google. These cannot log in with a password.
        private const val GOOGLE_PASSWORD = "GOOGLE_ACCOUNT"
    }

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var tvPasswordToggle: TextView
    private lateinit var cbRememberMe: CheckBox
    private lateinit var tvForgotPassword: TextView
    private lateinit var btnLogin: Button
    private lateinit var btnGoogle: Button
    private lateinit var tvSignUp: TextView
    private lateinit var chipRoleBuyer: TextView
    private lateinit var chipRoleSeller: TextView

    private var isPasswordVisible = false
    private var selectedRole = SignUpActivity.ROLE_BUYER

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        tvPasswordToggle = findViewById(R.id.tvPasswordToggle)
        cbRememberMe = findViewById(R.id.cbRememberMe)
        tvForgotPassword = findViewById(R.id.tvForgotPassword)
        btnLogin = findViewById(R.id.btnLogin)
        btnGoogle = findViewById(R.id.btnGoogle)
        tvSignUp = findViewById(R.id.tvSignUp)
        chipRoleBuyer = findViewById(R.id.chipRoleBuyer)
        chipRoleSeller = findViewById(R.id.chipRoleOwner)

        selectRole(SignUpActivity.ROLE_BUYER)
        chipRoleBuyer.setOnClickListener { selectRole(SignUpActivity.ROLE_BUYER) }
        chipRoleSeller.setOnClickListener { selectRole(SignUpActivity.ROLE_SELLER) }

        tvPasswordToggle.setOnClickListener { togglePasswordVisibility() }
        btnLogin.setOnClickListener { attemptLogin() }
        tvForgotPassword.setOnClickListener { showForgotPasswordDialog() }
        btnGoogle.setOnClickListener { showGoogleDialog() }

        tvSignUp.setOnClickListener {
            val intent = Intent(this, SignUpActivity::class.java)
            intent.putExtra(SignUpActivity.EXTRA_ROLE, selectedRole)
            startActivity(intent)
        }
    }

    private fun selectRole(role: String) {
        selectedRole = role
        setRolePill(chipRoleBuyer, role == SignUpActivity.ROLE_BUYER)
        setRolePill(chipRoleSeller, role == SignUpActivity.ROLE_SELLER)
    }

    private fun setRolePill(chip: TextView, selected: Boolean) {
        chip.setBackgroundResource(if (selected) R.drawable.bg_pill_selected else R.drawable.bg_pill_unselected)
        chip.setTextColor(if (selected) "#171819".toColorInt() else Color.WHITE)
    }

    private fun togglePasswordVisibility() {
        isPasswordVisible = !isPasswordVisible
        val cursorPosition = etPassword.selectionEnd
        etPassword.inputType = if (isPasswordVisible) {
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
        } else {
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        etPassword.setSelection(cursorPosition.coerceIn(0, etPassword.text.length))
    }

    private fun attemptLogin() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString()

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
        if (password.isEmpty()) {
            etPassword.error = "Enter your password"
            etPassword.requestFocus()
            return
        }

        lifecycleScope.launch {
            val user = AppDatabase.getInstance(this@LoginActivity).userDao().findByEmail(email)

            if (user == null || user.password != password) {
                etPassword.error = "Wrong email or password"
                etPassword.requestFocus()
                return@launch
            }
            if (user.role != selectedRole) {
                toast("This account is registered as ${roleLabel(user.role)}. Select ${roleLabel(user.role)} above.")
                return@launch
            }
            openHome(user.role, cbRememberMe.isChecked)
        }
    }

    // Forgot password: sets a new password for the account (no email is sent in this demo)
    private fun showForgotPasswordDialog() {
        val etResetEmail = dialogInput(
            "Registered email",
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        )
        val etNewPassword = dialogInput(
            "New password (min 6 characters)",
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        )
        val form = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
            addView(etResetEmail)
            addView(etNewPassword, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(10) })
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle("Reset password")
            .setView(form)
            .setPositiveButton("Reset", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val email = etResetEmail.text.toString().trim()
                val newPassword = etNewPassword.text.toString()

                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    toast("Enter a valid email")
                    return@setOnClickListener
                }
                if (newPassword.length < 6) {
                    toast("Password must be at least 6 characters")
                    return@setOnClickListener
                }

                lifecycleScope.launch {
                    val rows = AppDatabase.getInstance(this@LoginActivity)
                        .userDao()
                        .updatePassword(email, newPassword)
                    if (rows > 0) {
                        toast("Password updated. Log in with your new password.")
                        dialog.dismiss()
                    } else {
                        toast("No account found with this email")
                    }
                }
            }
        }
        dialog.show()
    }

    // Continue with Google: demo sign-in with a Google email address
    private fun showGoogleDialog() {
        val etGoogleEmail = dialogInput(
            "Google account email",
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        )
        val form = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
            addView(etGoogleEmail)
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle("Continue with Google (demo)")
            .setView(form)
            .setPositiveButton("Continue", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val email = etGoogleEmail.text.toString().trim()
                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    toast("Enter a valid Google email")
                    return@setOnClickListener
                }
                signInWithGoogle(email, dialog)
            }
        }
        dialog.show()
    }

    private fun signInWithGoogle(email: String, dialog: AlertDialog) {
        lifecycleScope.launch {
            val dao = AppDatabase.getInstance(this@LoginActivity).userDao()
            val existing = dao.findByEmail(email)

            val role: String
            if (existing == null) {
                // First sign-in creates the account with the selected role
                dao.insert(UserEntity(email, email.substringBefore("@"), GOOGLE_PASSWORD, selectedRole))
                role = selectedRole
            } else {
                if (existing.role != selectedRole) {
                    toast("This account is registered as ${roleLabel(existing.role)}. Select ${roleLabel(existing.role)} above.")
                    return@launch
                }
                role = existing.role
            }

            dialog.dismiss()
            openHome(role, rememberMe = false)
        }
    }

    private fun openHome(role: String, rememberMe: Boolean) {
        val target = if (role == SignUpActivity.ROLE_SELLER) {
            OwnerDashboardActivity::class.java
        } else {
            HomeActivity::class.java
        }
        startActivity(Intent(this, target).putExtra("remember_me", rememberMe))
        finish()
    }

    private fun roleLabel(role: String): String =
        if (role == SignUpActivity.ROLE_SELLER) "Seller" else "Buyer"

    private fun dialogInput(hintText: String, type: Int): EditText =
        EditText(this).apply {
            hint = hintText
            inputType = type
        }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}