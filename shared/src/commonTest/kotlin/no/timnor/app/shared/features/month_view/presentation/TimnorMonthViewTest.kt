package no.timnor.app.shared.features.month_view.presentation

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import no.timnor.app.shared.data.persistence.StoredWork
import no.timnor.app.shared.domain.time.utcEpochSecondsFromLocalDateTime
import no.timnor.app.shared.features.month_view.presentation.components.monthViewWorkGroups
import no.timnor.app.shared.features.month_view.presentation.components.monthViewWorksForDate
import no.timnor.app.shared.features.month_view.presentation.components.workTimelineHourLabel
import kotlin.test.Test
import kotlin.test.assertEquals

class TimnorMonthViewTest {
    @Test
    fun selectedDayWorksAreFilteredAndSortedByStartTime() {
        val selectedDate = LocalDate(2024, 5, 10)
        val early = work(1, selectedDate, LocalTime(8, 0))
        val late = work(2, selectedDate, LocalTime(13, 30))
        val otherProject = work(4, selectedDate, LocalTime(11, 0), projectId = 2)
        val otherDay = work(3, LocalDate(2024, 5, 11), LocalTime(7, 0))

        assertEquals(
            listOf(early, otherProject, late),
            monthViewWorksForDate(listOf(late, otherDay, early, otherProject), selectedDate),
        )
    }

    @Test
    fun timelineGroupsAreOrderedByHourAndKeepChronologicalEntries() {
        val date = LocalDate(2024, 5, 10)
        val laterInHour = work(1, date, LocalTime(9, 45))
        val earlierInHour = work(2, date, LocalTime(9, 5))
        val morning = work(3, date, LocalTime(8, 55))

        assertEquals(
            linkedMapOf(8 to listOf(morning), 9 to listOf(earlierInHour, laterInHour)),
            monthViewWorkGroups(listOf(laterInHour, morning, earlierInHour)),
        )
    }

    @Test
    fun entriesSpanningSeveralHoursAppearOnlyInTheirStartHour() {
        val date = LocalDate(2026, 12, 20)
        val first = work(1, date, LocalTime(18, 35)).copy(time = 4 * 3600)
        val second = work(2, date, LocalTime(20, 0)).copy(time = 2 * 3600)
        val third = work(3, date, LocalTime(22, 16)).copy(time = 240)
        val fourth = work(4, date, LocalTime(22, 34)).copy(time = 60)
        val fifth = work(5, date, LocalTime(22, 40)).copy(time = 12)
        val groups = monthViewWorkGroups(listOf(fifth, third, first, fourth, second))

        assertEquals(listOf(18, 20, 22), groups.keys.toList())
        assertEquals(listOf(first, second, third, fourth, fifth), groups.values.flatten())
        assertEquals(listOf("18:00", "20:00", "22:00"), groups.keys.map(::workTimelineHourLabel))
    }

    @Test
    fun midnightAndSingleDigitHoursKeepLeadingZero() {
        val date = LocalDate(2026, 12, 20)
        val midnight = work(1, date, LocalTime(0, 0))
        val morning = work(2, date, LocalTime(7, 59))
        val last = work(3, date, LocalTime(23, 59)).copy(time = 120)
        val groups = monthViewWorkGroups(listOf(last, midnight, morning))

        assertEquals(listOf("00:00", "07:00", "23:00"), groups.keys.map(::workTimelineHourLabel))
        assertEquals(listOf(midnight, morning, last), groups.values.flatten())
        assertEquals(emptyMap(), monthViewWorkGroups(emptyList()))
    }
}

private fun work(id: Int, date: LocalDate, time: LocalTime, projectId: Int = 1) = StoredWork(
    description = "Work $id",
    dateEpochSeconds = utcEpochSecondsFromLocalDateTime(LocalDateTime(date, time)),
    project = projectId,
    task = 0,
    time = 3_600,
    id = id,
)
