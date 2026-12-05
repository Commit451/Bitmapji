package com.commit451.bitmapji.sample

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ShowcaseEmojiTest {
    @Test
    fun hasExactlyTwentyDistinctChoicesWithStableNamesAndLabels() {
        val choices = ShowcaseEmoji.entries
        assertEquals(20, choices.size)
        assertEquals(20, choices.map { it.name }.toSet().size)
        assertEquals(20, choices.map { it.glyph }.toSet().size)
        assertEquals(20, choices.map { it.labelRes }.toSet().size)
        assertTrue(choices.all { it.glyph.isNotBlank() && it.labelRes != 0 })
    }
}
