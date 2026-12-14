package com.recepayizikirleri.app

import org.junit.Assert.*
import org.junit.Test

class ProgramTest {
    @Test fun twentyNineDayMonthCombinesFinalTwoDhikrs() {
        val tasks = Program.tasksForDay(29, 29)
        assertEquals(listOf("YA BEDİ", "YA VARİS"), tasks.map { it.name })
        assertEquals(listOf(29, 30), tasks.map { it.zikirIndex })
    }
    @Test fun thirtyDayMonthKeepsFinalDhikrsSeparate() {
        assertEquals("YA BEDİ", Program.tasksForDay(29, 30).single().name)
        assertEquals("YA VARİS", Program.tasksForDay(30, 30).single().name)
    }
    @Test fun twentyNineDayProgramRequiresBothFinalDhikrs() {
        assertFalse(Program.isFinished(29, 1000, 999))
        assertTrue(Program.isFinished(29, 1000, 1000))
    }
    @Test fun thirtyDayProgramFinishesOnlyAfterVarisOnDayThirty() {
        assertFalse(Program.isFinished(30, 1000, 999))
        assertFalse(Program.isFinished(30, 0, 1000))
        assertTrue(Program.isFinished(30, 1000, 1000))
    }
}
