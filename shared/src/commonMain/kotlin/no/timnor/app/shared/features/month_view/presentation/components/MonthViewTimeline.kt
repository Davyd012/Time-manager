package no.timnor.app.shared.features.month_view.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import no.timnor.app.core.repository.SharedWorkSyncIndicator
import no.timnor.app.shared.data.persistence.StoredProject
import no.timnor.app.shared.data.persistence.StoredWork
import no.timnor.app.shared.domain.project.workPayOre
import no.timnor.app.shared.domain.time.utcLocalDateTimeFromEpochSeconds
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.unknown_project
import no.timnor.app.shared.generated.resources.work_timeline_title
import no.timnor.app.shared.generated.resources.work_timeline_entry_count
import no.timnor.app.shared.ui.theme.timnorSpacing
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun MonthViewTimeline(
    works: List<StoredWork>,
    projects: List<StoredProject>,
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    showDuration: Boolean = true,
    showProjectMarker: Boolean = false,
    showEntryDetails: Boolean = false,
    linkedPlannorProjectNames: Map<Int, String> = emptyMap(),
    sharedWorkIndicators: Map<Int, SharedWorkSyncIndicator> = emptyMap(),
    nestedScrollConnection: NestedScrollConnection? = null,
    emptyContent: (@Composable (Modifier) -> Unit)? = null,
    bottomContent: (@Composable () -> Unit)? = null,
    onSelectWork: (StoredWork) -> Unit,
) {
    val unknownProject = stringResource(Res.string.unknown_project)
    val groupedWorks = remember(works) { monthViewWorkGroups(works) }
    val projectsById = remember(projects) { projects.associateBy(StoredProject::id) }
    val spacing = MaterialTheme.timnorSpacing
    val day = works.firstOrNull()?.let { utcLocalDateTimeFromEpochSeconds(it.dateEpochSeconds).date }
    val listState = key(day) { rememberLazyListState() }
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = shape ?: MaterialTheme.shapes.large,
    ) {
        Column {
            if (works.isEmpty() && emptyContent != null) {
                emptyContent(Modifier.weight(1f))
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f)
                        .then(if (nestedScrollConnection == null) Modifier else Modifier.nestedScroll(nestedScrollConnection))
                        .fillMaxWidth()
                        .testTag("work-timeline-list"),
                    state = listState,
                    contentPadding = PaddingValues(horizontal = spacing.medium, vertical = spacing.medium),
                    verticalArrangement = Arrangement.spacedBy(spacing.small),
                ) {
                    if (works.isNotEmpty()) {
                        item(key = "work-list-title", contentType = "title") {
                            WorkTimelineTitle(works.size)
                        }
                    }
                    groupedWorks.forEach { (hour, entries) ->
                        item(key = "hour-$hour", contentType = "hour") {
                            WorkTimelineHourHeader(hour)
                        }
                        items(entries, key = { "work-${it.id}" }, contentType = { "work" }) { work ->
                            WorkTimelineCard(
                                work = work,
                                projectName = projectsById[work.project]?.name ?: unknownProject,
                                payOre = workPayOre(work, projectsById[work.project]),
                                linkedProjectName = linkedPlannorProjectNames[work.project],
                                showDuration = showDuration,
                                showProjectMarker = showProjectMarker,
                                showEntryDetails = showEntryDetails,
                                syncIndicator = sharedWorkIndicators[work.id],
                                onClick = { onSelectWork(work) },
                            )
                        }
                    }
                }
            }
            bottomContent?.invoke()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WorkTimelineTitle(count: Int) {
    val spacing = MaterialTheme.timnorSpacing
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(spacing.extraSmall),
    ) {
        Text(
            text = stringResource(Res.string.work_timeline_title),
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = pluralStringResource(Res.plurals.work_timeline_entry_count, count, count),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun WorkTimelineHourHeader(hour: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().testTag("work-timeline-hour-$hour"),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = workTimelineHourLabel(hour),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.semantics { heading() },
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.outlineVariant,
        )
    }
}
