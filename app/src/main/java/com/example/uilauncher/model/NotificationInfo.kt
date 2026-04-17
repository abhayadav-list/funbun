package com.example.uilauncher.model

data class NotificationInfo(
    val id: String,
    val title: String,
    val text: String,
    val packageName: String,
    val postTime: Long
)
