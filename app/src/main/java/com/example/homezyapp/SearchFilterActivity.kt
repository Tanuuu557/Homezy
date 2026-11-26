package com.example.homezyapp

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class SearchFilterActivity : AppCompatActivity() {

    private val typeOptions = listOf("Apartment", "Villa", "Flat", "House")
    private val bedOptions = listOf("1", "2", "3", "4+")
    private val amenityOptions = listOf("Parking", "Lift", "Gym", "Garden", "Security")

    private val selectedTypes = mutableSetOf<String>()
    private val selectedAmenities = mutableSetOf<String>()
    private var selectedBed: String? = null

    private val typeChips = mutableMapOf<String, TextView>()
    private val bedChips = mutableMapOf<String, TextView>()
    private val amenityChips = mutableMapOf<String, TextView>()

    private lateinit var etLocation: EditText
    private lateinit var etMin: EditText
    private lateinit var etMax: EditText
    private lateinit var resultsBox: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(buildScreen())
        runSearch()
    }

    private fun buildScreen(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(DARK_BG)
        }

        // Header: back, title and reset
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(18), dp(20), dp(18), dp(12))
        }
        header.addView(
            textView("\u2039", 26f, TEXT_WHITE, true).apply {
                gravity = Gravity.CENTER
                setBackgroundResource(R.drawable.bg_home_tile)
                setOnClickListener { finish() }
            },
            LinearLayout.LayoutParams(dp(36), dp(36))
        )
        header.addView(
            textView("Search & filter", 18f, TEXT_WHITE, true),
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(12) }
        )
        header.addView(textView("Reset", 13f, LILAC, true).apply {
            setOnClickListener { resetFilters() }
        })
        root.addView(header, matchWidth())

        // Filter form
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), 0, dp(18), dp(18))
        }

        content.addView(sectionLabel("Location"))
        etLocation = inputBox("Area, street or property")
        content.addView(etLocation, matchWidth(dp(48)))

        content.addView(sectionLabel("Budget (₹)"))
        val budget = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        etMin = inputBox("Min", numeric = true)
        etMax = inputBox("Max", numeric = true)
        budget.addView(etMin, LinearLayout.LayoutParams(0, dp(48), 1f))
        budget.addView(etMax, LinearLayout.LayoutParams(0, dp(48), 1f).apply { marginStart = dp(8) })
        content.addView(budget, matchWidth())

        content.addView(sectionLabel("Property type"))
        content.addView(chipRow(typeOptions, typeChips) { label ->
            selectedTypes.toggle(label)
            refreshChips()
        }, matchWidth())

        content.addView(sectionLabel("Bedrooms"))
        content.addView(chipRow(bedOptions, bedChips) { label ->
            selectedBed = if (selectedBed == label) null else label
            refreshChips()
        }, matchWidth())

        content.addView(sectionLabel("Amenities"))
        content.addView(chipRow(amenityOptions, amenityChips) { label ->
            selectedAmenities.toggle(label)
            refreshChips()
        }, matchWidth())

        content.addView(
            textView("Show results", 15f, DARK_BG, true).apply {
                gravity = Gravity.CENTER
                setBackgroundResource(R.drawable.bg_login_button)
                setOnClickListener { runSearch() }
            },
            matchWidth(dp(48)).apply { topMargin = dp(16) }
        )

        resultsBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(resultsBox, matchWidth())

        val scroll = ScrollView(this).apply {
            isVerticalScrollBarEnabled = false
            addView(content)
        }
        root.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        root.addView(BottomNav.buyerBar(this, "search"), matchWidth(dp(64)))

        refreshChips()
        return root
    }

    private fun chipRow(
        options: List<String>,
        store: MutableMap<String, TextView>,
        onTap: (String) -> Unit
    ): View {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        options.forEachIndexed { index, label ->
            val chip = textView(label, 13f, TEXT_WHITE, true).apply {
                gravity = Gravity.CENTER
                setPadding(dp(16), 0, dp(16), 0)
                setOnClickListener { onTap(label) }
            }
            store[label] = chip
            row.addView(
                chip,
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36)).apply {
                    if (index > 0) marginStart = dp(8)
                }
            )
        }
        return HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(row)
        }
    }

    private fun refreshChips() {
        typeChips.forEach { (label, chip) -> paint(chip, label in selectedTypes) }
        bedChips.forEach { (label, chip) -> paint(chip, label == selectedBed) }
        amenityChips.forEach { (label, chip) -> paint(chip, label in selectedAmenities) }
    }

    private fun paint(chip: TextView, selected: Boolean) {
        chip.setBackgroundResource(if (selected) R.drawable.bg_pill_selected else R.drawable.bg_pill_unselected)
        chip.setTextColor(if (selected) DARK_BG else TEXT_WHITE)
    }

    private fun <T> MutableSet<T>.toggle(item: T) {
        if (!add(item)) remove(item)
    }

    private fun resetFilters() {
        etLocation.setText("")
        etMin.setText("")
        etMax.setText("")
        selectedTypes.clear()
        selectedAmenities.clear()
        selectedBed = null
        refreshChips()
        runSearch()
    }

    private fun runSearch() {
        val location = etLocation.text.toString().trim()
        val min = etMin.text.toString().trim().toLongOrNull()
        val max = etMax.text.toString().trim().toLongOrNull()

        lifecycleScope.launch {
            val all = AppDatabase.getInstance(this@SearchFilterActivity).propertyDao().getAll()
            val results = all.filter { matches(it, location, min, max) }
            showResults(results)
        }
    }

    private fun matches(p: Property, location: String, min: Long?, max: Long?): Boolean {
        if (location.isNotEmpty() &&
            !p.address.contains(location, ignoreCase = true) &&
            !p.title.contains(location, ignoreCase = true)
        ) return false

        if (selectedTypes.isNotEmpty() && selectedTypes.none { p.title.contains(it, ignoreCase = true) }) return false

        selectedBed?.let { bed ->
            val ok = if (bed == "4+") p.beds >= 4 else p.beds == bed.toInt()
            if (!ok) return false
        }

        if (!p.amenities.containsAll(selectedAmenities)) return false

        // Price text like "₹85,00,000" or "₹42,000/mo" is reduced to its digits
        val price = p.price.filter { it.isDigit() }.toLongOrNull() ?: return false
        if (min != null && price < min) return false
        if (max != null && price > max) return false

        return true
    }

    private fun showResults(list: List<Property>) {
        resultsBox.removeAllViews()
        resultsBox.addView(
            textView("${list.size} properties found", 13f, MUTED_TEXT).apply { setPadding(0, dp(16), 0, dp(10)) }
        )

        if (list.isEmpty()) {
            resultsBox.addView(textView("No properties match these filters.", 13f, MUTED_TEXT))
            return
        }

        list.forEach { property ->
            resultsBox.addView(
                propertyRow(property) {
                    startActivity(PropertyDetailsActivity.newIntent(this, property.id))
                },
                matchWidth().apply { bottomMargin = dp(10) }
            )
        }
    }
}