package no.timnor.app.shared.features.month_view.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.datetime.LocalDateTime
import no.timnor.app.core.repository.SharedWorkSyncIndicator
import no.timnor.app.shared.data.persistence.StoredWork
import no.timnor.app.shared.domain.time.utcLocalDateTimeFromEpochSeconds
import no.timnor.app.shared.features.root.presentation.home.components.workDurationLabel
import no.timnor.app.shared.features.root.presentation.home.components.workPayLabel
import no.timnor.app.shared.features.shared_hours.presentation.SharedWorkSyncLabel
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.plannor_link_24
import no.timnor.app.shared.generated.resources.plannor_linked_project_label
import no.timnor.app.shared.generated.resources.work_timeline_plannor_badge
import no.timnor.app.shared.generated.resources.work_entry_time_range
import no.timnor.app.shared.generated.resources.pay_decimal_separator
import no.timnor.app.shared.generated.resources.calendar_hour_abbreviation
import no.timnor.app.shared.generated.resources.duration_minute_abbreviation
import no.timnor.app.shared.generated.resources.duration_second_abbreviation
import no.timnor.app.shared.ui.theme.timnorSpacing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun WorkTimelineCard(
    work: StoredWork,
    projectName: String,
    payOre: Long?,
    linkedProjectName: String?,
    showDuration: Boolean,
    showProjectMarker: Boolean,
    showEntryDetails: Boolean,
    syncIndicator: SharedWorkSyncIndicator?,
    onClick: () -> Unit,
) {
    val spacing = MaterialTheme.timnorSpacing
    val colors = MaterialTheme.colorScheme
    val duration = if (showEntryDetails && showDuration) {
        workDurationLabel(work.time.toLong())
    } else {
        workTimelineDurationLabel(
            work.time,
            showDuration,
            stringResource(Res.string.pay_decimal_separator).single(),
            stringResource(Res.string.calendar_hour_abbreviation),
            stringResource(Res.string.duration_minute_abbreviation),
            stringResource(Res.string.duration_second_abbreviation),
        )
    }
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
            .heightIn(min = spacing.large * 2)
            .testTag("work-entry-${work.id}"),
        color = colors.surfaceContainerHigh,
        contentColor = colors.onSurface,
        border = BorderStroke(spacing.extraSmall / 4, colors.outlineVariant),
        shape = MaterialTheme.shapes.medium,
    ) {
        Box(Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(
                    horizontal = spacing.medium,
                    vertical = spacing.small,
                ),
                verticalArrangement = Arrangement.spacedBy(spacing.extraSmall),
            ) {
                WorkTimelineCardTitle(work.id, projectName, duration, payOre)
                WorkTimelineMetadata(work, projectName, linkedProjectName, showEntryDetails)
                if (work.description.isNotBlank()) {
                    Text(
                        text = work.description,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                syncIndicator?.let { SharedWorkSyncLabel(it) }
            }
            if (showProjectMarker) {
                Box(Modifier.matchParentSize()) {
                    Box(
                        modifier = Modifier.align(Alignment.CenterStart)
                            .padding(vertical = spacing.small)
                            .fillMaxHeight()
                            .width(spacing.extraSmall)
                            .clip(MaterialTheme.shapes.small)
                            .background(colors.secondary)
                            .testTag("work-entry-project-marker-${work.id}"),
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkTimelineCardTitle(
    workId: Int,
    projectName: String,
    durationLabel: String?,
    payOre: Long?,
) {
    val spacing = MaterialTheme.timnorSpacing
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        // Reserve room for both labels; use a vertical stack at narrow effective widths.
        val inline = maxWidth >= spacing.extraLarge * 8 * LocalDensity.current.fontScale
        val durationMaxWidth = maxWidth / 2
        if (durationLabel != null && inline) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.small),
                verticalAlignment = Alignment.Top,
            ) {
                WorkTimelineProjectTitle(projectName, Modifier.weight(1f))
                WorkTimelineDuration(
                    workId, durationLabel, payOre,
                    modifier = Modifier.widthIn(max = durationMaxWidth),
                    alignEnd = true,
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)) {
                WorkTimelineProjectTitle(projectName)
                if (durationLabel != null) {
                    WorkTimelineDuration(workId, durationLabel, payOre, alignEnd = false)
                }
            }
        }
    }
}

@Composable
private fun WorkTimelineProjectTitle(projectName: String, modifier: Modifier = Modifier) {
    Text(
        text = projectName,
        modifier = modifier,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WorkTimelineMetadata(
    work: StoredWork,
    projectName: String,
    linkedProjectName: String?,
    showEntryDetails: Boolean,
) {
    val spacing = MaterialTheme.timnorSpacing
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing.small),
        verticalArrangement = Arrangement.spacedBy(spacing.extraSmall),
    ) {
        if (showEntryDetails) WorkTimelineTimeRange(work)
        linkedProjectName?.let { name ->
            WorkTimelinePlannorBadge(projectName, name)
        }
    }
}

@Composable
private fun WorkTimelinePlannorBadge(projectName: String, linkedName: String) {
    val colors = MaterialTheme.colorScheme
    val spacing = MaterialTheme.timnorSpacing
    val label = if (projectName == linkedName) {
        stringResource(Res.string.work_timeline_plannor_badge)
    } else {
        stringResource(Res.string.plannor_linked_project_label, linkedName)
    }
    Surface(
        color = colors.secondaryContainer,
        contentColor = colors.onSecondaryContainer,
        shape = MaterialTheme.shapes.small,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = spacing.small, vertical = spacing.extraSmall),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.extraSmall),
        ) {
            Icon(
                painter = painterResource(Res.drawable.plannor_link_24),
                contentDescription = null,
                modifier = Modifier.size(spacing.medium),
            )
            Text(
                text = label,
                modifier = Modifier.weight(1f, fill = false),
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

@Composable
private fun WorkTimelineTimeRange(work: StoredWork) {
    val start = utcLocalDateTimeFromEpochSeconds(work.dateEpochSeconds)
    val end = utcLocalDateTimeFromEpochSeconds(work.dateEpochSeconds + work.time)
    Text(
        text = stringResource(Res.string.work_entry_time_range, start.hourAndMinute(), end.hourAndMinute()),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

private fun LocalDateTime.hourAndMinute(): String =
    "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"

@Composable
private fun WorkTimelineDuration(
    workId: Int,
    durationLabel: String,
    payOre: Long?,
    alignEnd: Boolean,
    modifier: Modifier = Modifier,
) {
    val alignment = if (alignEnd) Alignment.End else Alignment.Start
    val textAlign = if (alignEnd) TextAlign.End else TextAlign.Start
    Column(modifier, horizontalAlignment = alignment) {
        Text(
            text = durationLabel,
            modifier = Modifier.testTag("work-entry-duration-$workId"),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = textAlign,
        )
        payOre?.let {
            Text(
                text = workPayLabel(it),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = textAlign,
            )
        }
    }
}
