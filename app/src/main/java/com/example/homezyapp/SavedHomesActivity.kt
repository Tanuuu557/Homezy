package com.example.homezyapp

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class SavedHomesActivity : AppCompatActivity() {

    private lateinit var listBox: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(DARK_BG)
        }

        root.addView(
            textView("Saved homes", 22f, TEXT_WHITE, true),
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(dp(18), dp(22), dp(18), dp(4)) }
        )
        root.addView(
            textView("Homes you saved with the heart icon.", 12f, MUTED_TEXT),
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(dp(18), 0, dp(18), dp(14)) }
        )

        listBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), 0, dp(18), dp(18))
        }
        val scroll = ScrollView(this).apply {
            isVerticalScrollBarEnabled = false
            addView(listBox)
        }
        root.addView(scroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        root.addView(BottomNav.buyerBar(this, "saved"), matchWidth(dp(64)))

        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        loadSaved()
    }

    private fun loadSaved() {
        lifecycleScope.launch {
            val savedIds = Favorites.ids(this@SavedHomesActivity)
            val homes = AppDatabase.getInstance(this@SavedHomesActivity)
                .propertyDao()
                .getAll()
                .filter { it.id in savedIds }
            render(homes)
        }
    }

    private fun render(homes: List<Property>) {
        listBox.removeAllViews()
        if (homes.isEmpty()) {
            listBox.addView(textView("No saved homes yet. Tap the heart on a property to save it.", 13f, MUTED_TEXT))
            return
        }
        homes.forEach { property ->
            listBox.addView(
                propertyRow(property) {
                    startActivity(PropertyDetailsActivity.newIntent(this, property.id))
                },
                matchWidth().apply { bottomMargin = dp(10) }
            )
        }
    }
}