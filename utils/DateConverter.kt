package com.mendoza.bookrate.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateConverter {
    fun convertTimestampToDate(timestampInMilliseconds: Long, format: String): String? {
        try {
            // Create a Date object from the timestamp (assuming milliseconds)
            val date = Date(timestampInMilliseconds)

            // Create a SimpleDateFormat object with the desired format and locale
            val sdf = SimpleDateFormat(format, Locale.getDefault())

            // Format the Date object into a string
            return sdf.format(date)
        } catch (e: Exception) {
            e.printStackTrace()
            return null // Handle the error appropriately
        }
    }
}