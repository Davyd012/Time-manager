package no.timnor.app.shared.features.month_view.presentation.components

import kotlinx.datetime.LocalDate
import no.timnor.app.shared.data.persistence.StoredWork
import no.timnor.app.shared.domain.time.utcLocalDateTimeFromEpochSeconds

internal fun monthViewWorkGroups(works: List<StoredWork>): Map<Int, List<StoredWork>> =
    works.sortedBy(StoredWork::dateEpochSeconds)
        .groupBy { work -> utcLocalDateTimeFromEpochSeconds(work.dateEpochSeconds).hour }

internal fun monthViewWorksForDate(works: List<StoredWork>, date: LocalDate): List<StoredWork> =
    works.asSequence()
        .filter { work -> utcLocalDateTimeFromEpochSeconds(work.dateEpochSeconds).date == date }
        .sortedBy(StoredWork::dateEpochSeconds)
        .toList()

internal fun formatMonthViewDuration(seconds: Int, decimalSeparator: Char = ','): String = when {
    seconds >= 3_600 -> {
        val tenths = (seconds.toLong() * 10 + 1_800) / 3_600
        "${tenths / 10}$decimalSeparator${tenths % 10}h"
    }
    seconds >= 60 -> {
        val tenths = (seconds.toLong() * 10 + 30) / 60
        "${tenths / 10}$decimalSeparator${tenths % 10}m"
    }
    else -> "$seconds s"
}

internal fun workTimelineDurationLabel(
    seconds: Int,
    showDuration: Boolean,
    decimalSeparator: Char = ',',
): String? = if (showDuration) formatMonthViewDuration(seconds, decimalSeparator) else null

internal fun workTimelineHourLabel(hour: Int): String =
    "${hour.toString().padStart(2, '0')}:00"
