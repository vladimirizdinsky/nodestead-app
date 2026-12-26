package io.github.vladimirizdinsky.nodestead.core.ui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AvatarLetterTest {
    @Test
    fun emptyNameHasNoLetter() {
        assertNull(avatarLetter(""))
    }

    @Test
    fun blankNameHasNoLetter() {
        assertNull(avatarLetter("   "))
    }

    @Test
    fun lowercaseNameIsUppercased() {
        assertEquals("A", avatarLetter("alice"))
    }

    @Test
    fun multiWordNameUsesTheFirstWord() {
        assertEquals("L", avatarLetter("living room heater"))
    }

    @Test
    fun leadingSpacesAndSymbolsAreSkipped() {
        assertEquals("B", avatarLetter("  @bob"))
    }

    @Test
    fun nonAsciiLetterIsUppercased() {
        assertEquals("Š", avatarLetter("štefan"))
    }
}
