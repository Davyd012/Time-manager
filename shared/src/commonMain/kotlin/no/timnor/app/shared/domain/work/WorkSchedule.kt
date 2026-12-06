package no.timnor.app.shared.domain.work

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.isoDayNumber
import kotlinx.serialization.Serializable

@Serializable
data class RegularWorkHours(val startMinute: Int, val durationMinutes: Int) {
    init {
        require(startMinute in 0 until 24 * 60)
        require(durationMinutes in 1..24 * 60)
    }

    val startTime: LocalTime get() = LocalTime(startMinute / 60, startMinute % 60)
}

/** Keys are ISO weekdays, Monday (1) through Sunday (7). Missing days are off. */
@Serializable
data class WeeklyWorkSchedule(val days: Map<Int, RegularWorkHours>) {
    init {
        require(days.keys.all { it in 1..7 })
    }

    companion object {
        val Default = WeeklyWorkSchedule((1..5).associateWith(::defaultRegularWorkHours))
    }
}

internal fun defaultRegularWorkHours(weekday: Int): RegularWorkHours =
    RegularWorkHours(startMinute = 7 * 60, durationMinutes = if (weekday == 5) 330 else 480)

data class PlannedWorkDay(
    val date: LocalDate,
    val timeSeconds: Int,
    val startTime: LocalTime = LocalTime(7, 0),
)

fun plannedWorkDays(dates: List<LocalDate>, schedule: WeeklyWorkSchedule): List<PlannedWorkDay> =
    dates.mapNotNull { date ->
        schedule.days[date.dayOfWeek.isoDayNumber]?.let { hours ->
            PlannedWorkDay(date, hours.durationMinutes * 60, hours.startTime)
        }
    }

fun plannedWeekdayWork(dates: List<LocalDate>): List<PlannedWorkDay> =
    plannedWorkDays(dates, WeeklyWorkSchedule.Default)
