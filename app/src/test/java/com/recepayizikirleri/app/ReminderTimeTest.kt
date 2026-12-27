package com.recepayizikirleri.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReminderTimeTest {
    @Test fun manualTimeIsAcceptedAndValidated() {
        assertEquals(12 to 30, ReminderTime.parse("12:30"))
        assertEquals(9 to 5, ReminderTime.parse(" 9 : 05 "))
        assertNull(ReminderTime.parse("24:00"))
        assertNull(ReminderTime.parse("12:60"))
        assertNull(ReminderTime.parse("12:30:45"))
        assertNull(ReminderTime.parse("saat 12:30"))
    }

    @Test fun buttonsMoveInFiveMinuteSteps() {
        assertEquals("12:35", ReminderTime.adjust("12:30", 5))
        assertEquals("12:25", ReminderTime.adjust("12:30", -5))
        assertEquals("12:30", ReminderTime.adjust("12:30", 0))
    }

    @Test fun adjustmentWrapsAtMidnight() {
        assertEquals("00:00", ReminderTime.adjust("23:55", 5))
        assertEquals("23:55", ReminderTime.adjust("00:00", -5))
    }

    @Test fun invalidDraftCannotBeAdjusted() {
        assertNull(ReminderTime.adjust("geçersiz", 5))
        assertNull(ReminderTime.adjust("25:00", 5))
    }
}
