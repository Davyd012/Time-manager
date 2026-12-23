package no.timnor.app.shared.features.root.presentation.forms

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class DraftKeyTest {
    @Test
    fun preservesFieldBoundariesAndNullability() {
        assertNotEquals(draftKey("ab", "c"), draftKey("a", "bc"))
        assertNotEquals(draftKey(null), draftKey(""))
        assertNotEquals(draftKey("", null), draftKey(null, ""))
        assertNotEquals(draftKey("12:abc", " "), draftKey("12:abc "))
    }

    @Test
    fun combinationsWithDelimitersCannotCollide() {
        val values = listOf(null, "", "a", "a:b", "abc", "1:a", "🙂")
        for (first in values) for (second in values) for (otherFirst in values) for (otherSecond in values) {
            assertEquals(first == otherFirst && second == otherSecond,
                draftKey(first, second) == draftKey(otherFirst, otherSecond))
        }
    }

    @Test
    fun matchingDraftsIncludingRestoredValuesCompareEqual() {
        val original = draftKey("2026-12-22", "08:00", "09:30", "1", "30", "Test", 1, null)
        assertEquals(original, draftKey("2026-12-22", "08:00", "09:30", "1", "30", "Test", 1, null))
        assertNotEquals(original, draftKey("2026-12-22", "08:00", "09:30", "1", "30", "Test", 2, null))
        assertNotEquals(original, draftKey("2026-12-22", "08:00", "09:30", "1", "30", "Test", 1, 17))
    }
}
