package com.dongian.app.domain

import kotlin.math.max
import kotlin.math.roundToInt

object AdhdTextHelper {

    /**
     * Splits a Vietnamese story into short, readable 1-2 sentence beats
     * while avoiding splits inside quoted dialogue ('...' or "...").
     */
    fun splitIntoBeats(text: String): List<String> {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return emptyList()

        val rawSentences = mutableListOf<String>()
        val current = StringBuilder()
        var inSingleQuote = false
        var inDoubleQuote = false

        for (i in cleaned.indices) {
            val ch = cleaned[i]
            current.append(ch)

            when (ch) {
                '\'' -> inSingleQuote = !inSingleQuote
                '"', '“', '”' -> inDoubleQuote = !inDoubleQuote
            }

            val isQuoteCloser = (ch == '\'' && !inSingleQuote) || ((ch == '"' || ch == '”') && !inDoubleQuote)
            val prevWasSentenceEnd = i > 0 && cleaned[i - 1] in charArrayOf('.', '!', '?')
            val isSentenceEnd = (ch == '.' || ch == '!' || ch == '?') || (isQuoteCloser && prevWasSentenceEnd)
            val nextIsSpace = i + 1 < cleaned.length && cleaned[i + 1].isWhitespace()

            if (isSentenceEnd && nextIsSpace && !inSingleQuote && !inDoubleQuote) {
                val sentence = current.toString().trim()
                if (sentence.isNotEmpty()) {
                    rawSentences += sentence
                    current.clear()
                }
            }
        }
        val tail = current.toString().trim()
        if (tail.isNotEmpty()) rawSentences += tail

        if (rawSentences.size <= 1) return rawSentences

        // Merge only truly tiny fragments (< 18 chars) into neighbor so every beat feels worthwhile
        val beats = mutableListOf<String>()
        for (sentence in rawSentences) {
            if (beats.isNotEmpty() && (sentence.length < 18 || beats.last().length < 18)) {
                beats[beats.lastIndex] = "${beats.last()} $sentence"
            } else {
                beats += sentence
            }
        }
        return beats
    }

    /**
     * Computes clean whole-word anchor ranges for Vietnamese text:
     * bolds 2 words out of every 5-word rhythm (resetting after punctuation)
     * so eyes lock onto rhythm anchors without breaking Vietnamese diacritics.
     */
    fun anchorBoldRanges(text: String): List<IntRange> {
        if (text.isBlank()) return emptyList()

        val ranges = mutableListOf<IntRange>()
        var wordIndexInClause = 0
        var i = 0

        while (i < text.length) {
            while (i < text.length && text[i].isWhitespace()) i++
            if (i >= text.length) break

            val start = i
            while (i < text.length && !text[i].isWhitespace()) i++
            val end = i // exclusive

            val token = text.substring(start, end)
            val hasLettersOrDigits = token.any { it.isLetterOrDigit() }

            if (hasLettersOrDigits) {
                if (wordIndexInClause % 5 < 2) {
                    ranges += start until end
                }
                wordIndexInClause++
            }

            if (token.last() in charArrayOf('.', ',', ':', ';', '!', '?', '—')) {
                wordIndexInClause = 0
            }
        }
        return ranges
    }

    /**
     * Estimates relaxed reading time rounded to 15-second steps (minimum 15s).
     */
    fun estimateReadSeconds(text: String): Int {
        val words = text.trim().split(Regex("\\s+")).count { it.isNotBlank() }
        val rawSeconds = (words / 3.0).roundToInt()
        val rounded = ((rawSeconds + 14) / 15) * 15
        return max(15, rounded)
    }
}
