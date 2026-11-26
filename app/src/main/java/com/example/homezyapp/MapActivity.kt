package com.example.homezyapp

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MapActivity : AppCompatActivity() {

    private var properties: List<Property> = emptyList()
    private var selected: Property? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map)
        BottomNav.buyer(this, "map")

        lifecycleScope.launch {
            properties = AppDatabase.getInstance(this@MapActivity).propertyDao().getAll()
            selected = properties.firstOrNull()
        }

        // Pins select a property from the database
        listOf("mapPin1", "mapPin2", "mapPin3", "mapPin4").forEachIndexed { index, name ->
            view(name)?.setOnClickListener {
                properties.getOrNull(index)?.let { p ->
                    selected = p
                    Toast.makeText(this, "${p.title} - ${p.price}", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // Category chips search nearby places around the selected property
        val chips = listOf(
            "chipSchools" to "schools",
            "chipHospitals" to "hospitals",
            "chipTransport" to "bus stops and metro stations"
        )
        chips.forEach { (name, what) ->
            view(name)?.setOnClickListener {
                val area = selected?.address ?: "Pune"
                openMaps("geo:0,0?q=" + Uri.encode("$what near $area"))
            }
        }

        // Search area: the keyboard search key looks up the place
        (view("etSearchArea") as? TextView)?.setOnEditorActionListener { v, _, _ ->
            val query = v.text.toString().trim()
            if (query.isNotEmpty()) openMaps("geo:0,0?q=" + Uri.encode(query))
            true
        }

        view("btnViewLocation")?.setOnClickListener {
            val address = selected?.address ?: return@setOnClickListener
            openMaps("geo:0,0?q=" + Uri.encode(address))
        }

        view("btnDirections")?.setOnClickListener {
            val address = selected?.address ?: return@setOnClickListener
            try {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=" + Uri.encode(address))))
            } catch (e: ActivityNotFoundException) {
                openMaps("geo:0,0?q=" + Uri.encode(address))
            }
        }
    }

    // Finds a view by its ID name, so the screen still works if an optional view is missing
    private fun view(name: String): View? {
        val id = resources.getIdentifier(name, "id", packageName)
        return if (id == 0) null else findViewById<View>(id)
    }

    private fun openMaps(uri: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uri)))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "No maps app installed", Toast.LENGTH_SHORT).show()
        }
    }
}