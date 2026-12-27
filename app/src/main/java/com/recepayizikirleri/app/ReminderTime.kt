package com.recepayizikirleri.app

import java.util.Locale

/** Bildirim saatlerinin ortak, Android'den bağımsız liste ve ayarlama mantığı. */
object ReminderTime {
    const val STEP_MINUTES = 15
    private const val MINUTES_PER_DAY = 24 * 60
    private val timePattern = Regex("^\\s*(\\d{1,2})\\s*:\\s*(\\d{1,2})\\s*$")

    /** Kayıtlı SS:DD değerini (saat 0..23, dakika 0..59) doğrular. */
    fun parse(value: String): Pair<Int, Int>? {
        val match = timePattern.matchEntire(value) ?: return null
        val hour = match.groupValues[1].toIntOrNull() ?: return null
        val minute = match.groupValues[2].toIntOrNull() ?: return null
        return if (hour in 0..23 && minute in 0..59) hour to minute else null
    }

    fun format(hour: Int, minute: Int): String {
        require(hour in 0..23 && minute in 0..59) { "Geçersiz bildirim saati." }
        return String.format(Locale.US, "%02d:%02d", hour, minute)
    }

    /** Seçim penceresindeki saat listesi: 00–23. */
    fun hourOptions(): List<String> = (0..23).map { String.format(Locale.US, "%02d", it) }

    /** Seçim penceresindeki dakika listesi: 00–59; böylece 1 dakika hassasiyet sağlanır. */
    fun minuteOptions(): List<String> = (0..59).map { String.format(Locale.US, "%02d", it) }

    /** Verilen saati deltaMinutes kadar kaydırır; gece yarısında başa döner. */
    fun adjust(value: String, deltaMinutes: Int): String? {
        val (hour, minute) = parse(value) ?: return null
        val totalMinutes = (hour * 60 + minute + deltaMinutes).mod(MINUTES_PER_DAY)
        return format(totalMinutes / 60, totalMinutes % 60)
    }
}
