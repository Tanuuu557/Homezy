package com.example.homezyapp

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var progressBar: ProgressBar
    private var progress = 0

    private val progressRunnable = object : Runnable {
        override fun run() {
            progress += 2
            progressBar.progress = progress
            if (progress < 100) {
                handler.postDelayed(this, 30L)
            } else {
                goToLogin()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        progressBar = findViewById(R.id.splashProgress)
        progressBar.progress = 0
        handler.postDelayed(progressRunnable, 30L)
    }

    private fun goToLogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    override fun onDestroy() {
        handler.removeCallbacks(progressRunnable)
        super.onDestroy()
    }
}