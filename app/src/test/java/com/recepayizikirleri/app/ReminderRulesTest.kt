package com.recepayizikirleri.app

import com.recepayizikirleri.app.notifications.ReminderRules
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderRulesTest {
    @Test fun dailyReminderOnlyWhenNothingStarted() {
        assertTrue(ReminderRules.shouldShow(ReminderRules.DAILY, 4, 30, mapOf(4 to 0)))
        assertFalse(ReminderRules.shouldShow(ReminderRules.DAILY, 4, 30, mapOf(4 to 1)))
        assertFalse(ReminderRules.shouldShow(ReminderRules.DAILY, 4, 30, mapOf(4 to 1000)))
    }

    @Test fun incompleteReminderAfterStartingOneTask() {
        assertFalse(ReminderRules.shouldShow(ReminderRules.INCOMPLETE, 4, 30, mapOf(4 to 0)))
        assertTrue(ReminderRules.shouldShow(ReminderRules.INCOMPLETE, 4, 30, mapOf(4 to 450)))
        assertFalse(ReminderRules.shouldShow(ReminderRules.INCOMPLETE, 4, 30, mapOf(4 to 1000)))
    }

    @Test fun twentyNineDayLastDayTreatsBediAndVarisIndependently() {
        assertTrue(ReminderRules.shouldShow(ReminderRules.INCOMPLETE, 29, 29, mapOf(29 to 1000, 30 to 0)))
        assertTrue(ReminderRules.shouldShow(ReminderRules.INCOMPLETE, 29, 29, mapOf(29 to 700, 30 to 300)))
        assertFalse(ReminderRules.shouldShow(ReminderRules.INCOMPLETE, 29, 29, mapOf(29 to 1000, 30 to 1000)))
        assertTrue(ReminderRules.shouldShow(ReminderRules.DAILY, 29, 29, mapOf(29 to 0, 30 to 0)))
        assertFalse(ReminderRules.shouldShow(ReminderRules.DAILY, 29, 29, mapOf(29 to 10, 30 to 0)))
    }
}
