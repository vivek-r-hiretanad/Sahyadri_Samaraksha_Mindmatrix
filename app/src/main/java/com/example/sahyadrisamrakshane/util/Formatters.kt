package com.example.sahyadrisamrakshane.util

fun Double.format4(): String = String.format("%.4f", this)

fun timeAgo(timestamp: Long): String {
    val minutes = ((System.currentTimeMillis() - timestamp) / 60000).coerceAtLeast(1)
    if (minutes < 60) return "$minutes minutes ago"
    val hours = minutes / 60
    if (hours < 24) return "$hours hours ago"
    return "${hours / 24} days ago"
}
