package com.recepayizikirleri.app

import android.icu.util.IslamicCalendar
import java.util.Calendar

data class HijriDate(val day: Int, val month: Int, val year: Int, val monthName: String) {
    val display: String get() = "$day $monthName $year"
}

object HijriDateProvider {
    private val months = listOf(
        "Muharrem", "Safer", "Rebiülevvel", "Rebiülahir", "Cemaziyelevvel", "Cemaziyelahir",
        "Recep", "Şaban", "Ramazan", "Şevval", "Zilkade", "Zilhicce"
    )

    fun today(offsetDays: Int = 0): HijriDate {
        val calendar = IslamicCalendar()
        calendar.timeInMillis = System.currentTimeMillis()\n        calendar.add(Calendar.DAY_OF_MONTH, offsetDays.coerceIn(-2, 2))
        val month = calendar.get(Calendar.MONTH).coerceIn(0, 11)
        return HijriDate(
            day = calendar.get(Calendar.DAY_OF_MONTH),
            month = month + 1,
            year = calendar.get(Calendar.YEAR),
            monthName = months[month]
        )
    }
}
