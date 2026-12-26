package no.timnor.app.shared.features.root.presentation.home.new_work

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.style.TextOverflow
import no.timnor.app.core.repository.SharedWorkSyncIndicator
import no.timnor.app.shared.data.persistence.StoredProject
import no.timnor.app.shared.features.root.presentation.newProject.components.ProjectHourlyRateLabel
import no.timnor.app.shared.features.shared_hours.presentation.SharedWorkSyncLabel
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.arrow_right
import no.timnor.app.shared.generated.resources.cancel
import no.timnor.app.shared.generated.resources.done
import no.timnor.app.shared.generated.resources.plannor_linked_project_label
import no.timnor.app.shared.generated.resources.plannor_linked_project_unavailable
import no.timnor.app.shared.generated.resources.plannor_tab
import no.timnor.app.shared.generated.resources.project_filter_no_results
import no.timnor.app.shared.generated.resources.project_filter_search_hint
import no.timnor.app.shared.generated.resources.select_project_title
import no.timnor.app.shared.generated.resources.work_all_projects
import no.timnor.app.shared.generated.resources.work_local_project
import no.timnor.app.shared.generated.resources.work_project_required
import no.timnor.app.shared.generated.resources.work_recent_projects
import no.timnor.app.shared.ui.theme.timnorDimensions
import no.timnor.app.shared.ui.theme.timnorSpacing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Keep the selected project visible; scrolling is only a shortcut to alternatives. */
@Composable
internal fun WorkProjectPicker(
    projects: List<StoredProject>,
    recentProjectIds: List<Int>,
    linkedPlannorProjectNames: Map<Int, String>,
    sharedProjectIndicators: Map<Int, SharedWorkSyncIndicator>,
    selectedProjectId: Int?,
    onProjectSelected: (Int) -> Unit,
    onCreateProject: () -> Unit,
) {
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    val spacing = MaterialTheme.timnorSpacing
    val selectedProject = projects.firstOrNull { it.id == selectedProjectId }
    val recent = remember(projects, recentProjectIds, selectedProjectId) {
        val byId = projects.associateBy(StoredProject::id)
        (recentProjectIds.mapNotNull(byId::get) + projects)
            .distinctBy(StoredProject::id).filterNot { it.id == selectedProjectId }.take(5)
    }
    Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
        WorkEntryProjectHeader(onCreateProject)
        OutlinedCard(onClick = { searchOpen = true }, modifier = Modifier.fillMaxWidth().semantics { this.selected = selectedProject != null }
            .testTag(selectedProject?.let { "project-selector-${it.id}" } ?: "selected-work-project")) {
            Row(
                Modifier.fillMaxWidth().padding(spacing.medium),
                horizontalArrangement = Arrangement.spacedBy(spacing.small),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    if (selectedProject != null) {
                        Text(selectedProject.name, style = MaterialTheme.typography.titleMedium)
                        WorkProjectMetadata(selectedProject, linkedPlannorProjectNames[selectedProject.id], sharedProjectIndicators[selectedProject.id])
                    } else {
                        Text(stringResource(Res.string.work_project_required), style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error)
                    }
                }
                Icon(painterResource(Res.drawable.arrow_right), stringResource(Res.string.select_project_title))
            }
        }
        if (projects.size > 1) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val showRecent = maxWidth / LocalDensity.current.fontScale.coerceAtLeast(1f) >= spacing.extraLarge * 8
                Column(verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)) {
                    if (showRecent && recent.isNotEmpty()) {
                        Text(stringResource(Res.string.work_recent_projects), style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(spacing.small)) {
                            items(recent, key = StoredProject::id) { project ->
                                OutlinedCard(
                                    onClick = { onProjectSelected(project.id) },
                                    modifier = Modifier.width(spacing.extraLarge * 5).heightIn(min = MaterialTheme.timnorDimensions.minTouchTarget)
                                        .semantics { this.selected = false }.testTag("project-selector-${project.id}"),
                                ) {
                                    Column(Modifier.padding(spacing.small)) {
                                        Text(project.name, style = MaterialTheme.typography.bodyMedium, maxLines = 2,
                                            overflow = TextOverflow.Ellipsis)
                                        Text(stringResource(if (project.id in linkedPlannorProjectNames)
                                            Res.string.plannor_tab else Res.string.work_local_project),
                                            style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                    TextButton(onClick = { searchOpen = true }, modifier = Modifier.align(Alignment.End).testTag("all-work-projects")) {
                        Text(stringResource(Res.string.work_all_projects))
                    }
                }
            }
        }
    }
    if (searchOpen) {
        WorkProjectSearchDialog(projects, linkedPlannorProjectNames, sharedProjectIndicators, selectedProjectId,
            onSelect = { onProjectSelected(it); searchOpen = false }, onDismiss = { searchOpen = false })
    }
}

@Composable
internal fun WorkProjectMetadata(project: StoredProject, linkedName: String?, indicator: SharedWorkSyncIndicator?) {
    Text(
        when {
            linkedName == null -> stringResource(Res.string.work_local_project)
            linkedName.isBlank() -> stringResource(Res.string.plannor_linked_project_unavailable)
            else -> stringResource(Res.string.plannor_linked_project_label, linkedName)
        },
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    ProjectHourlyRateLabel(project.hourlyRateOre)
    indicator?.let { SharedWorkSyncLabel(it) }
}

@Composable
private fun WorkProjectSearchDialog(
    projects: List<StoredProject>,
    linkedNames: Map<Int, String>,
    indicators: Map<Int, SharedWorkSyncIndicator>,
    selectedId: Int?,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val spacing = MaterialTheme.timnorSpacing
    val results = remember(projects, linkedNames, query) { projects.filter { it.name.contains(query.trim(), ignoreCase = true) ||
        linkedNames[it.id]?.contains(query.trim(), ignoreCase = true) == true } }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.select_project_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth().testTag("work-project-search"),
                    singleLine = true, label = { Text(stringResource(Res.string.project_filter_search_hint)) })
                if (results.isEmpty()) Text(stringResource(Res.string.project_filter_no_results))
                else LazyColumn(Modifier.fillMaxWidth().heightIn(max = MaterialTheme.timnorDimensions.projectPickerMaxHeight),
                    verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                    items(results, key = StoredProject::id) { project ->
                        OutlinedCard(onClick = { onSelect(project.id) }, modifier = Modifier.fillMaxWidth().testTag("project-search-${project.id}")) {
                            Row(Modifier.padding(spacing.small), verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(spacing.small)) {
                                Column(Modifier.weight(1f)) {
                                    Text(project.name, style = MaterialTheme.typography.titleSmall)
                                    WorkProjectMetadata(project, linkedNames[project.id], indicators[project.id])
                                }
                                if (project.id == selectedId) Icon(painterResource(Res.drawable.done), null,
                                    tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel)) } },
    )
}
