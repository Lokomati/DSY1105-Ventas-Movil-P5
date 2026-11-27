package com.example.dsy1105_004v2026.util

import java.text.NumberFormat
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private const val DATE_PATTERN = "dd/MM/yyyy"
    private const val DATE_TIME_PATTERN = "dd/MM/yyyy HH:mm"
    private val locale: Locale = Locale.forLanguageTag("es-CL")
    private val dateRegex = Regex("^\\d{2}/\\d{2}/\\d{4}$")

    fun formatDate(millis: Long): String =
        SimpleDateFormat(DATE_PATTERN, locale).format(Date(millis))

    fun formatDateTime(millis: Long): String =
        SimpleDateFormat(DATE_TIME_PATTERN, locale).format(Date(millis))

    fun parseDate(text: String): Long? {
        val clean = text.trim()
        if (!dateRegex.matches(clean)) return null
        return try {
            val sdf = SimpleDateFormat(DATE_PATTERN, locale)
            sdf.isLenient = false
            sdf.parse(clean)?.time
        } catch (e: ParseException) {
            null
        }
    }

    fun startOfDay(millis: Long): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = millis
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun formatClp(amount: Long): String =
        "$" + NumberFormat.getIntegerInstance(locale).format(amount)
}
