package com.example.homezyapp

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class EditPropertyActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PROPERTY_ID = "property_id"

        fun newIntent(context: Context, propertyId: String): Intent {
            return Intent(context, EditPropertyActivity::class.java)
                .putExtra(EXTRA_PROPERTY_ID, propertyId)
        }
    }

    private lateinit var current: Property
    private val dao by lazy { AppDatabase.getInstance(this).propertyDao() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_list_property)

        val id = intent.getStringExtra(EXTRA_PROPERTY_ID) ?: ""

        lifecycleScope.launch {
            val property = dao.findById(id)
            if (property == null) {
                Toast.makeText(this@EditPropertyActivity, "Property not found", Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }
            current = property
            fillFields(property)
        }

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }

        findViewById<View>(R.id.btnSubmitProperty).setOnClickListener { saveChanges() }
    }

    private fun fillFields(p: Property) {
        findViewById<EditText>(R.id.etPropertyPrice).setText(p.price)
        findViewById<EditText>(R.id.etPropertyAddress).setText(p.address)
        findViewById<EditText>(R.id.etBeds).setText(p.beds.toString())
        findViewById<EditText>(R.id.etBaths).setText(p.baths.toString())
        findViewById<EditText>(R.id.etArea).setText(p.area)
    }

    private fun saveChanges() {
        val price = findViewById<EditText>(R.id.etPropertyPrice).text.toString().trim()
        val address = findViewById<EditText>(R.id.etPropertyAddress).text.toString().trim()
        val beds = findViewById<EditText>(R.id.etBeds).text.toString().trim().toIntOrNull()
        val baths = findViewById<EditText>(R.id.etBaths).text.toString().trim().toIntOrNull()
        val area = findViewById<EditText>(R.id.etArea).text.toString().trim()

        if (price.isEmpty() || address.isEmpty() || beds == null || baths == null || area.isEmpty()) {
            Toast.makeText(this, "Please fill in all property details", Toast.LENGTH_SHORT).show()
            return
        }

        val updated = current.copy(
            price = price,
            address = address,
            beds = beds,
            baths = baths,
            area = area
        )

        lifecycleScope.launch {
            val rows = dao.update(updated)
            if (rows > 0) {
                Toast.makeText(this@EditPropertyActivity, "Listing updated", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@EditPropertyActivity, "Update failed", Toast.LENGTH_SHORT).show()
            }
        }
    }
}