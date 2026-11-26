package com.example.homezyapp

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class PropertyPhotosActivity : AppCompatActivity() {

    private var targetSlot = 0
    private lateinit var photoViews: List<ImageView>

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null && targetSlot in photoViews.indices) {
            photoViews[targetSlot].setImageURI(uri)
            photoViews[targetSlot].tag = "filled"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_property_photos)

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }

        photoViews = listOf<ImageView>(
            findViewById(R.id.ivPhoto1),
            findViewById(R.id.ivPhoto2),
            findViewById(R.id.ivPhoto3),
            findViewById(R.id.ivPhoto4),
            findViewById(R.id.ivPhoto5)
        )

        // Tapping a photo slot replaces that photo
        photoViews.forEachIndexed { index, view ->
            view.setOnClickListener {
                targetSlot = index
                pickImage.launch("image/*")
            }
        }

        // "Add photo" fills the first empty slot
        findViewById<View>(R.id.btnAddPhoto).setOnClickListener {
            val emptySlot = photoViews.indexOfFirst { it.tag == null }
            if (emptySlot == -1) {
                showToast("All photo slots are full")
                return@setOnClickListener
            }
            targetSlot = emptySlot
            pickImage.launch("image/*")
        }

        findViewById<View>(R.id.btnUploadFloorPlan).setOnClickListener {
            showToast("Floor plan upload coming soon")
        }

        findViewById<View>(R.id.btnPreview).setOnClickListener {
            showToast("Preview coming soon")
        }

        findViewById<View>(R.id.btnPublish).setOnClickListener {
            showToast("Photos saved")
            finish()
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}