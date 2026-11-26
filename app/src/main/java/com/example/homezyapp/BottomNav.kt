package com.example.homezyapp

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

object BottomNav {

    private class Tab(
        val key: String,
        val label: String,
        val icon: String,
        val viewIds: List<String>,
        val target: (Activity) -> Intent
    )

    private val buyerTabs = listOf(
        Tab("home", "Home", "\u2302", listOf("navHome"), { a -> Intent(a, HomeActivity::class.java) }),
        Tab("search", "Search", "\u2315", listOf("navSearch"), { a -> Intent(a, SearchFilterActivity::class.java) }),
        Tab("saved", "Saved", "\u2661", listOf("navSaved"), { a -> Intent(a, SavedHomesActivity::class.java) }),
        Tab("map", "Map", "\u25B1", listOf("navMap"), { a -> Intent(a, MapActivity::class.java) }),
        Tab("profile", "Profile", "\u2619", listOf("navProfile"), { a -> Intent(a, ProfileActivity::class.java) })
    )

    private val sellerTabs = listOf(
        Tab("dashboard", "Dashboard", "\u2302", listOf("navDashboard"), { a -> Intent(a, OwnerDashboardActivity::class.java) }),
        Tab("listings", "Listings", "\u2630", listOf("navListings"), { a -> Intent(a, MyPropertiesActivity::class.java) }),
        Tab("enquiries", "Enquiries", "\u25B1", listOf("navEnquiries", "navOwnerEnquiries"),
            { a -> OwnerRequestsActivity.newIntent(a, OwnerRequestsActivity.TAB_ENQUIRIES) }),
        Tab("visits", "Visits", "\u25A6", listOf("navVisits"),
            { a -> OwnerRequestsActivity.newIntent(a, OwnerRequestsActivity.TAB_VISITS) }),
        Tab("profile", "Profile", "\u2619", listOf("navProfile", "navOwnerProfile"), { a -> Intent(a, OwnerProfileActivity::class.java) })
    )

    // Call from a buyer screen that has a bottom bar in its XML
    fun buyer(activity: AppCompatActivity, active: String) = attach(activity, buyerTabs, active)

    // Call from a seller screen that has a bottom bar in its XML
    fun seller(activity: AppCompatActivity, active: String) = attach(activity, sellerTabs, active)

    // Builds a bottom bar in code, for screens without an XML layout
    fun buyerBar(activity: Activity, active: String): View = buildBar(activity, buyerTabs, active)

    private fun attach(activity: Activity, tabs: List<Tab>, active: String) {
        tabs.forEach { tab ->
            val view = tab.viewIds.firstNotNullOfOrNull { findView(activity, it) } ?: return@forEach
            view.setOnClickListener { go(activity, tab, active) }
        }
    }

    private fun findView(activity: Activity, name: String): View? {
        val id = activity.resources.getIdentifier(name, "id", activity.packageName)
        return if (id == 0) null else activity.findViewById<View>(id)
    }

    private fun go(activity: Activity, tab: Tab, active: String) {
        if (tab.key == active) return
        activity.startActivity(tab.target(activity).addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT))
    }

    private fun buildBar(activity: Activity, tabs: List<Tab>, active: String): View {
        val bar = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#111214"))
        }
        tabs.forEach { tab ->
            val color = if (tab.key == active) Color.parseColor("#B49ADD") else Color.parseColor("#A2A2AA")
            val item = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                isClickable = true
                isFocusable = true
                setOnClickListener { go(activity, tab, active) }
            }
            item.addView(TextView(activity).apply {
                text = tab.icon
                textSize = 20f
                setTextColor(color)
                gravity = Gravity.CENTER
            })
            item.addView(TextView(activity).apply {
                text = tab.label
                textSize = 10f
                setTextColor(color)
                gravity = Gravity.CENTER
            })
            bar.addView(item, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f))
        }
        return bar
    }
}