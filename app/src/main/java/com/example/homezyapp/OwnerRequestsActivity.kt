package com.example.homezyapp

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.toColorInt
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class OwnerRequestsActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_TAB = "tab"
        const val TAB_ENQUIRIES = "enquiries"
        const val TAB_VISITS = "visits"

        fun newIntent(context: Context, tab: String): Intent =
            Intent(context, OwnerRequestsActivity::class.java).putExtra(EXTRA_TAB, tab)
    }

    private val requestDao by lazy { AppDatabase.getInstance(this).requestDao() }
    private val propertyDao by lazy { AppDatabase.getInstance(this).propertyDao() }

    private val dark by lazy { "#171819".toColorInt() }
    private val primary by lazy { "#B49ADD".toColorInt() }
    private val muted by lazy { "#A2A2AA".toColorInt() }

    private lateinit var tabEnquiries: TextView
    private lateinit var tabVisits: TextView
    private lateinit var listContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(buildScreen())
        showTab(intent.getStringExtra(EXTRA_TAB) ?: TAB_VISITS)
    }

    // ---------- Screen layout (built in code) ----------

    private fun buildScreen(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(dark)
        }

        root.addView(
            styledText("Requests", 22f, Color.WHITE, bold = true),
            lp(top = 22, left = 18, bottom = 14)
        )

        val tabRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        tabEnquiries = pill("Enquiries") { showTab(TAB_ENQUIRIES) }
        tabVisits = pill("Visits") { showTab(TAB_VISITS) }
        tabRow.addView(tabEnquiries, lp(width = ViewGroup.LayoutParams.WRAP_CONTENT, height = dp(36)))
        tabRow.addView(tabVisits, lp(width = ViewGroup.LayoutParams.WRAP_CONTENT, height = dp(36), left = 8))
        root.addView(tabRow, lp(left = 18, bottom = 14))

        listContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), 0, dp(18), dp(16))
        }
        val scroll = ScrollView(this).apply {
            isVerticalScrollBarEnabled = false
            addView(listContainer)
        }
        root.addView(scroll, lp(height = 0, weight = 1f))

        root.addView(buildBottomNav(), lp(height = dp(60)))
        return root
    }

    private fun buildBottomNav(): View {
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setBackgroundColor("#111214".toColorInt())
        }

        val items: List<Pair<String, () -> Unit>> = listOf(
            "Dashboard" to { startActivity(Intent(this, OwnerDashboardActivity::class.java)) },
            "Listings" to { startActivity(Intent(this, MyPropertiesActivity::class.java)) },
            "Enquiries" to { showTab(TAB_ENQUIRIES) },
            "Visits" to { showTab(TAB_VISITS) },
            "Profile" to { startActivity(Intent(this, OwnerProfileActivity::class.java)) }
        )

        items.forEach { (label, action) ->
            val item = styledText(label, 10f, muted).apply {
                gravity = Gravity.CENTER
                setPadding(0, dp(18), 0, dp(18))
                setOnClickListener { action() }
            }
            nav.addView(item, lp(width = 0, height = ViewGroup.LayoutParams.MATCH_PARENT, weight = 1f))
        }
        return nav
    }

    // ---------- Loading data ----------

    private fun showTab(tab: String) {
        setPill(tabEnquiries, tab == TAB_ENQUIRIES)
        setPill(tabVisits, tab == TAB_VISITS)
        listContainer.removeAllViews()

        lifecycleScope.launch {
            if (tab == TAB_ENQUIRIES) loadEnquiries() else loadVisits()
        }
    }

    private suspend fun loadEnquiries() {
        val items = requestDao.enquiries()
        if (items.isEmpty()) {
            listContainer.addView(emptyText("No enquiries yet"))
            return
        }

        for (e in items) {
            val card = card()
            card.addView(styledText(e.buyerName, 15f, Color.WHITE, bold = true))
            card.addView(styledText(propertyTitle(e.propertyId), 11f, muted), lp(top = 3))
            card.addView(styledText(e.message, 13f, Color.WHITE), lp(top = 10))
            listContainer.addView(card, lp(bottom = 10))
        }
    }

    private suspend fun loadVisits() {
        val items = requestDao.visits()
        if (items.isEmpty()) {
            listContainer.addView(emptyText("No visit requests yet"))
            return
        }

        for (v in items) {
            val card = card()
            card.addView(styledText(v.buyerName, 15f, Color.WHITE, bold = true))
            card.addView(
                styledText("${propertyTitle(v.propertyId)}\n${v.date} · ${v.time}", 11f, muted),
                lp(top = 3)
            )
            card.addView(styledText("Status: ${v.status}", 11f, primary), lp(top = 6))

            if (v.status == AppDatabase.STATUS_PENDING) {
                val buttons = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
                buttons.addView(
                    actionButton("Accept", isPrimary = true) { updateVisit(v.id, AppDatabase.STATUS_ACCEPTED) },
                    lp(width = 0, height = dp(38), weight = 1f)
                )
                buttons.addView(
                    actionButton("Reject", isPrimary = false) { updateVisit(v.id, AppDatabase.STATUS_REJECTED) },
                    lp(width = 0, height = dp(38), weight = 1f, left = 8)
                )
                card.addView(buttons, lp(top = 12))
            }

            listContainer.addView(card, lp(bottom = 10))
        }
    }

    private fun updateVisit(id: Long, status: String) {
        lifecycleScope.launch {
            requestDao.setVisitStatus(id, status)
            Toast.makeText(this@OwnerRequestsActivity, "Visit ${status.lowercase()}", Toast.LENGTH_SHORT).show()
            showTab(TAB_VISITS)
        }
    }

    private suspend fun propertyTitle(id: String): String {
        val property = propertyDao.findById(id) ?: return "Unknown property"
        return "${property.title} - ${property.price}"
    }

    // ---------- Small view helpers ----------

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(14), dp(14), dp(14), dp(14))
        setBackgroundResource(R.drawable.bg_home_card)
    }

    private fun emptyText(message: String): TextView =
        styledText(message, 13f, muted).apply { setPadding(0, dp(20), 0, 0) }

    private fun styledText(value: String, size: Float, color: Int, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
        }

    private fun pill(label: String, onClick: () -> Unit): TextView =
        TextView(this).apply {
            text = label
            gravity = Gravity.CENTER
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setPadding(dp(18), 0, dp(18), 0)
            setOnClickListener { onClick() }
        }

    private fun setPill(view: TextView, selected: Boolean) {
        view.setBackgroundResource(
            if (selected) R.drawable.bg_pill_selected else R.drawable.bg_pill_unselected
        )
        view.setTextColor(if (selected) dark else Color.WHITE)
    }

    private fun actionButton(label: String, isPrimary: Boolean, onClick: () -> Unit): TextView =
        TextView(this).apply {
            text = label
            gravity = Gravity.CENTER
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(if (isPrimary) dark else Color.WHITE)
            setBackgroundResource(if (isPrimary) R.drawable.bg_login_button else R.drawable.bg_home_tile)
            setOnClickListener { onClick() }
        }

    private fun lp(
        width: Int = ViewGroup.LayoutParams.MATCH_PARENT,
        height: Int = ViewGroup.LayoutParams.WRAP_CONTENT,
        weight: Float = 0f,
        left: Int = 0,
        top: Int = 0,
        right: Int = 0,
        bottom: Int = 0
    ): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(width, height, weight).apply {
            setMargins(dp(left), dp(top), dp(right), dp(bottom))
        }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}