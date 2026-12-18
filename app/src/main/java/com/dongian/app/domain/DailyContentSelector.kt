package com.dongian.app.domain

import java.time.LocalDate

object DailyContentSelector {
    /**
     * Picks an index deterministically from [date] + optional [offset] so
     * both the app and the home-screen widget show the same item on a given day.
     */
    fun indexForDate(date: LocalDate, totalCount: Int, offset: Int = 0): Int {
        if (totalCount <= 0) return -1
        val raw = (date.toEpochDay() + offset) % totalCount.toLong()
        return ((raw + totalCount) % totalCount).toInt()
    }
}
