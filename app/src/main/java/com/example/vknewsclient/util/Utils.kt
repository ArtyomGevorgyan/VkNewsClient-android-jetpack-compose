package com.example.vknewsclient.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun mapTimestampToDate(timestamp: Long): String {
    val date = Date(timestamp)
    return SimpleDateFormat("d MMMM yyyy, hh:mm", Locale.getDefault()).format(date)
}

fun formatStatisticsCount(count: Int): String {
    return if (count > 100_000) {
        String.format("%sK", count / 1000)
    } else if (count > 1000) {
        String.format("%.1fK", count / 1000f)
    } else {
        count.toString()
    }
}