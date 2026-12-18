package com.dongian.app

import com.dongian.app.domain.DailyContentSelector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DailyContentSelectorTest {

    @Test
    fun returnsMinusOneForEmptyList() {
        assertEquals(-1, DailyContentSelector.indexForDate(LocalDate.of(2026, 12, 18), 0))
    }

    @Test
    fun deterministicForSameDateAndRotatesNextDay() {
        val date = LocalDate.of(2026, 12, 18)
        val idx1 = DailyContentSelector.indexForDate(date, 30)
        val idx2 = DailyContentSelector.indexForDate(date, 30)
        val nextDayIdx = DailyContentSelector.indexForDate(date.plusDays(1), 30)

        assertEquals(idx1, idx2)
        assertNotEquals(idx1, nextDayIdx)
        assertEquals((idx1 + 1) % 30, nextDayIdx)
    }

    @Test
    fun handlesNegativeOffsetsSafely() {
        val idx = DailyContentSelector.indexForDate(LocalDate.of(1970, 1, 1), 30, offset = -5)
        assertTrue(idx in 0 until 30)
        assertEquals(25, idx)
    }
}
