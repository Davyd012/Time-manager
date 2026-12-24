package no.timnor.app.shared.features.root.presentation.home.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.text.rememberTextMeasurer
import kotlinx.datetime.LocalDate
import no.timnor.app.shared.domain.calendar.formatCalendarDayHours
import no.timnor.app.shared.domain.calendar.monthGridDates
import no.timnor.app.shared.domain.calendar.weekDates
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.pay_decimal_separator
import no.timnor.app.shared.generated.resources.calendar_hour_abbreviation
import no.timnor.app.shared.generated.resources.duration_hours_short
import no.timnor.app.shared.generated.resources.duration_minutes_short
import no.timnor.app.shared.ui.theme.timnorSpacing
import org.jetbrains.compose.resources.stringResource

internal data class CalendarDuration(val full: String, val display: String?, val weekDisplay: String?)

internal data class CalendarGridMetrics(
    val gap: Int,
    val rowHeight: Int,
    val weekHeight: Int,
    val headerHeight: Int,
    val weekdayLength: Int,
    val durations: Map<LocalDate, CalendarDuration>,
)

@Composable
internal fun calendarGridMetrics(
    width: Int,
    month: LocalDate,
    selectedDate: LocalDate,
    secondsByDate: Map<LocalDate, Int>,
    weekdays: List<String>,
    calendarSpacing: CalendarSpacing,
    progress: Float,
): CalendarGridMetrics {
    val spacing = MaterialTheme.timnorSpacing
    val typography = MaterialTheme.typography
    val measurer = rememberTextMeasurer(cacheSize = 96)
    val gap = with(LocalDensity.current) {
        lerp(spacing.extraSmall / 2, calendarSpacing.gap, progress).roundToPx()
    }
    val cellWidth = (width - gap * 6) / 7
    fun measure(text: String, style: TextStyle) = measurer.measure(text, style, softWrap = false).size
    fun fits(text: String) = measure(text, typography.labelSmall).width <= cellWidth
    val weekdayLength = (3 downTo 1).firstOrNull { length ->
        weekdays.all { measure(it.take(length), typography.labelMedium).width <= cellWidth }
    } ?: 1
    val week = weekDates(selectedDate)
    val decimalSeparator = stringResource(Res.string.pay_decimal_separator).single()
    val hourUnit = stringResource(Res.string.calendar_hour_abbreviation)
    val durations = mutableMapOf<LocalDate, CalendarDuration>()
    var durationHeight = 0
    for (date in week + monthGridDates(month.year, month.month.ordinal + 1)) {
        val seconds = secondsByDate[date]?.toLong() ?: continue
        if (seconds <= 0 || date in durations) continue
        val full = workDurationLabel(seconds)
        val minutes = (seconds + 30) / 60
        val display = when {
            fits(full) -> full
            minutes > 60 && minutes % 60 != 0L -> {
                val hoursPart = stringResource(Res.string.duration_hours_short, minutes / 60)
                val minutesPart = stringResource(Res.string.duration_minutes_short, minutes % 60)
                if (fits(hoursPart) && fits(minutesPart)) "$hoursPart\n$minutesPart" else null
            }
            else -> null
        }
        val weekDisplay = if (date in week) {
            "${formatCalendarDayHours(seconds, decimalSeparator)}$hourUnit".takeIf(::fits)
        } else null
        durations[date] = CalendarDuration(full, display, weekDisplay)
        if (date.month == month.month && date.year == month.year) {
            val height = display?.let { measure(it, typography.labelSmall).height }
                ?: with(LocalDensity.current) { spacing.small.roundToPx() }
            durationHeight = maxOf(durationHeight, height)
        }
    }
    val dateHeight = measure("28", typography.titleMedium).height
    val headerHeight = measure(weekdays.first(), typography.labelMedium).height
    return with(LocalDensity.current) {
        CalendarGridMetrics(
            gap = gap,
            rowHeight = maxOf(calendarSpacing.rowHeight.roundToPx(), dateHeight + durationHeight + gap * 2),
            weekHeight = maxOf((spacing.extraLarge * 2).roundToPx(), headerHeight + dateHeight +
                measure("0", typography.labelSmall).height + spacing.extraSmall.roundToPx()),
            headerHeight = headerHeight + calendarSpacing.sectionGap.roundToPx(),
            weekdayLength = weekdayLength,
            durations = durations,
        )
    }
}
