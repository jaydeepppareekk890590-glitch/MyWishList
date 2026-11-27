package com.example.mywishlist

import org.junit.Assert.*
import org.junit.Test

class WishRulesTest {
    @Test fun normalizesTitleWhitespace() {
        assertEquals("Learn guitar", WishRules.cleanTitle("  Learn\n\t guitar  "))
        assertEquals("旅行計画", WishRules.cleanTitle("  旅行計画  "))
    }

    @Test fun rejectsBlankAndLongTitles() {
        assertFalse(WishRules.validTitle(""))
        assertFalse(WishRules.validTitle("  \n\t "))
        assertTrue(WishRules.validTitle("A"))
        assertTrue(WishRules.validTitle("A".repeat(80)))
        assertFalse(WishRules.validTitle("A".repeat(81)))
        assertTrue(WishRules.validTitle("  Read a book  "))
    }

    @Test fun notesAreOptionalAndBounded() {
        assertTrue(WishRules.validDescription(""))
        assertTrue(WishRules.validDescription("Notes\nwith more than one line"))
        assertTrue(WishRules.validDescription("A".repeat(2000)))
        assertFalse(WishRules.validDescription("A".repeat(2001)))
    }
}
