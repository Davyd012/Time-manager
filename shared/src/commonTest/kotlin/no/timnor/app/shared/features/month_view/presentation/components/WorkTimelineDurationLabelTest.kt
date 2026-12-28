package no.timnor.app.shared.features.month_view.presentation.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class WorkTimelineDurationLabelTest {
    @Test
    fun durationLabelsRespectTheProvidedLanguage() {
        assertNull(workTimelineDurationLabel(8_280, false, ',', "t", "min", "sek"))
        assertEquals("2,3 t", workTimelineDurationLabel(8_280, true, ',', "t", "min", "sek"))
        assertEquals("2.3 h", workTimelineDurationLabel(8_280, true, '.', "h", "min", "sec"))
        assertEquals("2,3 ч", workTimelineDurationLabel(8_280, true, ',', "ч", "мин", "сек"))
    }
}
