package com.example.uilauncher.model

import android.graphics.drawable.Drawable

data class AppInfo(
    val label: CharSequence,
    val packageName: String,
    val icon: Drawable
)
