package no.timnor.app.shared.features.root.presentation.home.components

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import no.timnor.app.shared.ui.theme.TimnorSpacing

class CalendarSpacingTest {
    private val spacing = TimnorSpacing()

    @Test
    fun widthHeightAndLargeTextCanEachRequireCompactSpacing() {
        val compact = spacing.calendarSpacing(320.dp, 800.dp, 5, 1f)
        assertEquals(48.dp, compact.rowHeight)
        assertEquals(8.dp, compact.margin)
        assertEquals(compact, spacing.calendarSpacing(420.dp, 480.dp, 5, 1f))
        assertEquals(compact, spacing.calendarSpacing(420.dp, 800.dp, 5, 2f))
    }

    @Test
    fun normalPhoneUsesAvailableSpaceAndReservesRoomForSixthWeek() {
        val five = spacing.calendarSpacing(412.dp, 684.dp, 5, 1f)
        val six = spacing.calendarSpacing(412.dp, 684.dp, 6, 1f)
        assertTrue(five.rowHeight > 60.dp)
        assertTrue(five.margin > 14.dp)
        assertTrue(five.inset > 10.dp)
        assertTrue(five.rowHeight > six.rowHeight)
        assertTrue(six.rowHeight > 48.dp)
    }

    @Test
    fun largeWindowsStopGrowingAtRoomySpacing() {
        val roomy = spacing.calendarSpacing(520.dp, 960.dp, 6, 1f)
        assertEquals(72.dp, roomy.rowHeight)
        assertEquals(24.dp, roomy.margin)
        assertEquals(8.dp, roomy.gap)
        assertEquals(roomy, spacing.calendarSpacing(900.dp, 1400.dp, 6, 1f))
    }
}
