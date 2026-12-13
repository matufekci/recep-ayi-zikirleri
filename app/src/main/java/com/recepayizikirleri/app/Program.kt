package com.recepayizikirleri.app

data class ZikirDefinition(val day: Int, val name: String)

object Program {
    val items = listOf(
        "YA RAHMAN", "YA RAHİM", "YA SELAM", "YA MÜMİN", "YA CEBBAR", "YA MÜTEKEBBİR",
        "YA BARİ", "YA KAHHAR", "YA FETTAH", "YA KABID", "YA HAFID", "YA BASİR",
        "YA GAFUR", "YA ALİYY", "YA CELİL", "YA BAİS", "YA HAKK", "YA METİN",
        "YA HAMİD", "YA ZAHİR", "YA BERR", "YA RAUF", "YA MALİKÜL MÜLK", "YA MUKSİT",
        "YA GANİYY", "YA MUĞNİ", "YA NAFİ", "YA HADİ", "YA BEDİ", "YA VARİS"
    ).mapIndexed { index, name -> ZikirDefinition(index + 1, name) }

    data class Task(val programDay: Int, val zikirIndex: Int, val name: String)

    fun tasksForDay(day: Int, monthLength: Int): List<Task> {
        require(monthLength == 29 || monthLength == 30)
        require(day in 1..monthLength)
        return if (monthLength == 29 && day == 29) {
            listOf(Task(29, 29, "YA BEDİ"), Task(29, 30, "YA VARİS"))
        } else listOf(Task(day, day, items[day - 1].name))
    }

    fun isFinished(monthLength: Int, bedi: Int, varis: Int): Boolean =
        if (monthLength == 29) bedi >= 1000 && varis >= 1000 else varis >= 1000
}
