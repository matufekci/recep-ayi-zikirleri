package com.recepayizikirleri.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReminderTimeTest {
    @Test fun storedTimeIsValidated() {
        assertEquals(12 to 30, ReminderTime.parse("12:30"))
        assertEquals(9 to 5, ReminderTime.parse(" 9 : 05 "))
        assertNull(ReminderTime.parse("24:00"))
        assertNull(ReminderTime.parse("12:60"))
        assertNull(ReminderTime.parse("12:30:45"))
        assertNull(ReminderTime.parse("saat 12:30"))
    }

    @Test fun preciseSelectionListsCoverEveryHourAndMinute() {
        val hours = ReminderTime.hourOptions()
        val minutes = ReminderTime.minuteOptions()
        assertEquals(24, hours.size)
        assertEquals("00", hours.first())
        assertEquals("23", hours.last())
        assertEquals(60, minutes.size)
        assertEquals("00", minutes.first())
        assertEquals("59", minutes.last())
    }

    @Test fun quickButtonsMoveInFifteenMinuteSteps() {
        assertEquals("12:45", ReminderTime.adjust("12:30", 15))
        assertEquals("12:15", ReminderTime.adjust("12:30", -15))
        assertEquals("12:30", ReminderTime.adjust("12:30", 0))
        assertEquals("12:07", ReminderTime.format(12, 7))
        assertEquals("12:22", ReminderTime.adjust("12:07", 15))
    }

    @Test fun adjustmentWrapsAtMidnight() {
        assertEquals("00:00", ReminderTime.adjust("23:45", 15))
        assertEquals("23:45", ReminderTime.adjust("00:00", -15))
    }

    @Test fun invalidStoredValueCannotBeAdjusted() {
        assertNull(ReminderTime.adjust("geçersiz", 15))
        assertNull(ReminderTime.adjust("25:00", 15))
    }
}
