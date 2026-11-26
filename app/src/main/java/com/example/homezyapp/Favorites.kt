package com.example.homezyapp

import android.content.Context
import android.widget.TextView
import android.widget.Toast

object Favorites {

    private const val PREFS_NAME = "homezy_prefs"
    private const val KEY_IDS = "favorite_ids"

    fun ids(context: Context): Set<String> =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getStringSet(KEY_IDS, emptySet()) ?: emptySet()

    // Returns true if the property is now saved, false if it was removed
    fun toggle(context: Context, propertyId: String): Boolean {
        val current = ids(context).toMutableSet()
        val nowSaved = if (current.contains(propertyId)) {
            current.remove(propertyId)
            false
        } else {
            current.add(propertyId)
            true
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(KEY_IDS, current)
            .apply()
        return nowSaved
    }

    // Shows the heart state and toggles it when tapped
    fun bindHeart(context: Context, heart: TextView, propertyId: String) {
        heart.text = if (propertyId in ids(context)) "♥" else "♡"
        heart.setOnClickListener {
            val saved = toggle(context, propertyId)
            heart.text = if (saved) "♥" else "♡"
            Toast.makeText(context, if (saved) "Saved" else "Removed from saved", Toast.LENGTH_SHORT).show()
        }
    }
}