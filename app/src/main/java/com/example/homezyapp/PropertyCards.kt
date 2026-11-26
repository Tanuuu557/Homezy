package com.example.homezyapp

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.text.InputType
import android.view.Gravity
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

val LILAC: Int = Color.parseColor("#B49ADD")
val MUTED_TEXT: Int = Color.parseColor("#A2A2AA")
val DARK_BG: Int = Color.parseColor("#171819")
val TEXT_WHITE: Int = Color.WHITE

fun Context.dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

fun matchWidth(height: Int = ViewGroup.LayoutParams.WRAP_CONTENT): LinearLayout.LayoutParams =
    LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height)

fun Context.textView(text: String, size: Float, color: Int, bold: Boolean = false): TextView =
    TextView(this).apply {
        this.text = text
        textSize = size
        setTextColor(color)
        if (bold) setTypeface(null, Typeface.BOLD)
    }

fun Context.sectionLabel(text: String): TextView =
    textView(text, 14f, TEXT_WHITE, true).apply { setPadding(0, dp(16), 0, dp(8)) }

fun Context.inputBox(hintText: String, numeric: Boolean = false): EditText =
    EditText(this).apply {
        hint = hintText
        setHintTextColor(MUTED_TEXT)
        setTextColor(TEXT_WHITE)
        textSize = 14f
        setBackgroundResource(R.drawable.bg_login_input)
        setPadding(dp(14), 0, dp(14), 0)
        inputType = if (numeric) InputType.TYPE_CLASS_NUMBER else InputType.TYPE_CLASS_TEXT
    }

// One property as a tappable row: photo, price, title and address
fun Context.propertyRow(property: Property, onClick: () -> Unit): LinearLayout {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(10), dp(10), dp(10), dp(10))
        setBackgroundResource(R.drawable.bg_home_card)
        isClickable = true
        isFocusable = true
        setOnClickListener { onClick() }
    }

    val image = ImageView(this).apply {
        setImageResource(property.imageRes)
        scaleType = ImageView.ScaleType.CENTER_CROP
        setBackgroundResource(R.drawable.bg_property_placeholder)
    }
    row.addView(image, LinearLayout.LayoutParams(dp(78), dp(68)))

    val details = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(12), 0, 0, 0)
    }
    details.addView(textView(property.price, 14f, LILAC, true))
    details.addView(textView(property.title, 12f, TEXT_WHITE, true))
    details.addView(textView(property.address, 11f, MUTED_TEXT))
    row.addView(details, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))

    return row
}