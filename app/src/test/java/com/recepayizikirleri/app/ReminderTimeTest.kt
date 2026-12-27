package com.recepayizikirleri.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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

    @Test fun listContainsFifteenMinuteChoices() {
        val options = ReminderTime.options()
        assertEquals(96, options.size)
        assertEquals("00:00", options.first())
        assertEquals("00:15", options[1])
        assertEquals("23:45", options.last())
        assertTrue(options.contains("12:30"))
    }

    @Test fun listKeepsAnOlderNonQuarterHourValue() {
        val options = ReminderTime.options("12:07")
        assertEquals(97, options.size)
        assertTrue(options.contains("12:07"))
        assertTrue(options.contains("12:00"))
        assertTrue(options.contains("12:15"))
    }

    @Test fun buttonsMoveInFifteenMinuteSteps() {
        assertEquals("12:45", ReminderTime.adjust("12:30", 15))
        assertEquals("12:15", ReminderTime.adjust("12:30", -15))
        assertEquals("12:30", ReminderTime.adjust("12:30", 0))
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
