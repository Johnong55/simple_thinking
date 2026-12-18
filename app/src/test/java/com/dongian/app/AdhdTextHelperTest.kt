package com.dongian.app

import com.dongian.app.domain.AdhdTextHelper
import com.dongian.app.domain.model.PhilosophyItem
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class AdhdTextHelperTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun splitsAllBundledStoriesIntoCleanBeats() {
        val file = listOf(
            File("src/main/assets/philosophies.json"),
            File("app/src/main/assets/philosophies.json")
        ).first { it.exists() }

        val items = json.decodeFromString<List<PhilosophyItem>>(file.readText())
        assertTrue(items.size >= 30)

        items.forEach { item ->
            val beats = AdhdTextHelper.splitIntoBeats(item.story)
            assertTrue("Story ${item.id} should have at least 2 beats", beats.size >= 2)
            beats.forEach { beat ->
                assertTrue("Empty beat in ${item.id}", beat.isNotBlank())
            }
        }
    }

    @Test
    fun doesNotBreakInsideQuotedDialogue() {
        val sample = "Ông cười bảo: 'Hôm nay trời đẹp quá. Đi uống trà đi!' Rồi ông xách ấm bước ra sân."
        val beats = AdhdTextHelper.splitIntoBeats(sample)
        assertEquals(2, beats.size)
        assertTrue(beats[0].contains("'Hôm nay trời đẹp quá. Đi uống trà đi!'"))
    }

    @Test
    fun anchorBoldRangesStayWithinBoundsAndHighlightWholeWords() {
        val sample = "Người có ADHD thường đọc nhanh hơn khi có vài chữ đậm làm điểm tựa."
        val ranges = AdhdTextHelper.anchorBoldRanges(sample)
        assertTrue(ranges.isNotEmpty())
        ranges.forEach { range ->
            assertTrue(range.first >= 0)
            assertTrue(range.last < sample.length)
            assertTrue(sample.substring(range).none { it.isWhitespace() })
        }
    }

    @Test
    fun readingTimeIsPositiveMultipleOfFifteen() {
        val shortTime = AdhdTextHelper.estimateReadSeconds("Một câu ngắn.")
        val longerTime = AdhdTextHelper.estimateReadSeconds("Từ ".repeat(90))
        assertEquals(15, shortTime)
        assertTrue(longerTime >= 30)
        assertEquals(0, longerTime % 15)
    }
}
