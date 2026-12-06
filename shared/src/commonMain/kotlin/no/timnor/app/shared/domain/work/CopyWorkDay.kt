package no.timnor.app.shared.domain.work

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import no.timnor.app.shared.data.persistence.StoredProject
import no.timnor.app.shared.data.persistence.StoredWork
import no.timnor.app.shared.domain.project.hourlyRateFor
import no.timnor.app.shared.domain.time.utcEpochSecondsFromLocalDateTime
import no.timnor.app.shared.domain.time.utcLocalDateTimeFromEpochSeconds

fun workDayCopies(
    source: LocalDate,
    destination: LocalDate,
    projects: List<StoredProject>,
    works: List<StoredWork>,
): List<StoredWork> {
    if (source == destination || works.any { it.startDate == destination }) return emptyList()
    val projectsById = projects.associateBy(StoredProject::id)
    return works.mapNotNull { work ->
        if (work.time <= 0 || work.startDate != source) return@mapNotNull null
        val project = projectsById[work.project] ?: return@mapNotNull null
        val start = utcLocalDateTimeFromEpochSeconds(work.dateEpochSeconds)
        work.copy(
            id = 0,
            dateEpochSeconds = utcEpochSecondsFromLocalDateTime(LocalDateTime(destination, start.time)),
            appliedHourlyRateOre = project.hourlyRateFor(destination),
        )
    }
}

internal val StoredWork.startDate: LocalDate
    get() = utcLocalDateTimeFromEpochSeconds(dateEpochSeconds).date
