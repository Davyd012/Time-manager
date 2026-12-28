package no.timnor.app.shared.features.month_view.presentation

import no.timnor.app.shared.features.month_view.presentation.components.formatMonthViewDuration
import kotlin.test.Test
import kotlin.test.assertEquals

class MonthViewDurationFormatTest {
    @Test
    fun durationUsesLocalizedDecimalHoursMinutesAndSeconds() {
        assertEquals("1,5 t", formatMonthViewDuration(5_400, ',', "t", "min", "sek"))
        assertEquals("1.5 h", formatMonthViewDuration(5_400, '.', "h", "min", "sec"))
        assertEquals("1,5 ч", formatMonthViewDuration(5_400, ',', "ч", "мин", "сек"))
        assertEquals("1,5 мин", formatMonthViewDuration(90, ',', "ч", "мин", "сек"))
        assertEquals("30 сек", formatMonthViewDuration(30, ',', "ч", "мин", "сек"))
    }
}
