package no.timnor.app.shared.features.root.presentation.projects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import no.timnor.app.core.repository.SharedWorkSyncIndicator
import no.timnor.app.shared.data.persistence.StoredProject
import no.timnor.app.shared.features.root.domain.TimnorHomeError
import no.timnor.app.shared.features.root.domain.TimnorHomeUiState
import no.timnor.app.shared.features.root.domain.TimnorHomeViewModel
import no.timnor.app.shared.features.root.presentation.home.new_work.BoundWorkEntrySheet
import no.timnor.app.shared.features.root.presentation.home.new_work.WorkProjectMetadata
import no.timnor.app.shared.features.root.presentation.newProject.components.ProjectEditorSheet
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.cancel
import no.timnor.app.shared.generated.resources.clock_add
import no.timnor.app.shared.generated.resources.clock_outline
import no.timnor.app.shared.generated.resources.delete
import no.timnor.app.shared.generated.resources.delete_project_confirmation
import no.timnor.app.shared.generated.resources.delete_project_title
import no.timnor.app.shared.generated.resources.edit
import no.timnor.app.shared.generated.resources.icon_add
import no.timnor.app.shared.generated.resources.month_add_hours
import no.timnor.app.shared.generated.resources.no_projects
import no.timnor.app.shared.generated.resources.project_add
import no.timnor.app.shared.generated.resources.project_filter_no_results
import no.timnor.app.shared.generated.resources.project_filter_search_hint
import no.timnor.app.shared.generated.resources.project_hub_actions
import no.timnor.app.shared.generated.resources.project_more_24
import no.timnor.app.shared.generated.resources.projects_title
import no.timnor.app.shared.generated.resources.stopwatch_project_locked
import no.timnor.app.shared.generated.resources.storage_error
import no.timnor.app.shared.generated.resources.work_add_for_project
import no.timnor.app.shared.ui.theme.timnorDimensions
import no.timnor.app.shared.ui.theme.timnorSpacing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun TimnorProjectsScreen(state: TimnorHomeUiState, viewModel: TimnorHomeViewModel, modifier: Modifier = Modifier) {
    var showWorkEditor by rememberSaveable { mutableStateOf(false) }
    var showProjectEditor by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    val spacing = MaterialTheme.timnorSpacing
    val recentByProject = remember(state.works) { state.works.groupBy { it.project }.mapValues { (_, works) ->
        works.maxOf { it.dateEpochSeconds }
    } }
    val filtered = remember(state.projects, state.linkedPlannorProjectNames, query, recentByProject) {
        state.projects.filter {
            it.name.contains(query.trim(), ignoreCase = true) ||
                state.linkedPlannorProjectNames[it.id]?.contains(query.trim(), ignoreCase = true) == true
        }.sortedWith(compareByDescending<StoredProject> { recentByProject[it.id] ?: Long.MIN_VALUE }
            .thenBy { it.name.lowercase() }.thenBy { it.id })
    }

    fun openWork(projectId: Int?) {
        viewModel.beginProjectWork(projectId)
        showWorkEditor = true
    }

    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = MaterialTheme.timnorDimensions.formMaxWidth).fillMaxWidth(),
                contentPadding = PaddingValues(spacing.medium),
                verticalArrangement = Arrangement.spacedBy(spacing.small),
            ) {
                item {
                    ProjectHubHeader(
                        onCreate = { viewModel.cancelProjectEdit(); showProjectEditor = true },
                        onLog = { openWork(null) },
                        canLog = state.projects.isNotEmpty(),
                    )
                }
                if (state.error == TimnorHomeError.ACTIVE_STOPWATCH_PROJECT || state.error == TimnorHomeError.STORAGE) {
                    item { Text(stringResource(if (state.error == TimnorHomeError.STORAGE) Res.string.storage_error
                        else Res.string.stopwatch_project_locked), color = MaterialTheme.colorScheme.error) }
                }
                if (state.projects.isNotEmpty()) {
                    item {
                        OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth().testTag("project-hub-search"),
                            singleLine = true, label = { Text(stringResource(Res.string.project_filter_search_hint)) })
                    }
                }
                if (filtered.isEmpty()) item {
                    Text(stringResource(if (state.projects.isEmpty()) Res.string.no_projects else Res.string.project_filter_no_results))
                }
                items(filtered, key = StoredProject::id) { project ->
                    ProjectHubRow(
                        project = project,
                        linkedName = state.linkedPlannorProjectNames[project.id],
                        syncIndicator = state.sharedWorkIndicatorsByProject[project.id],
                        onLog = { openWork(project.id) },
                        onEdit = { viewModel.editProject(project); showProjectEditor = true },
                        onDelete = { viewModel.deleteProject(project) },
                    )
                }
            }
        }
    }
    if (showWorkEditor) BoundWorkEntrySheet(state, viewModel) { showWorkEditor = false }
    if (showProjectEditor) ProjectEditorSheet(
        state = state,
        onProjectNameChange = viewModel::updateProjectName,
        onProjectDescriptionChange = viewModel::updateProjectDescription,
        onProjectHourlyRateChange = viewModel::updateProjectHourlyRate,
        onProjectWeekendRateChange = viewModel::updateProjectWeekendRate,
        onRegularHoursChange = viewModel::updateRegularHours,
        onSaveProject = viewModel::saveProject,
        onDismiss = { showProjectEditor = false; viewModel.cancelProjectEdit() },
    )
}

@Composable
private fun ProjectHubHeader(onCreate: () -> Unit, onLog: () -> Unit, canLog: Boolean) {
    val spacing = MaterialTheme.timnorSpacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.small)) {
            Text(stringResource(Res.string.projects_title), Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall)
            IconButton(onClick = onCreate, modifier = Modifier.testTag("project-hub-create")) {
                Icon(painterResource(Res.drawable.icon_add), stringResource(Res.string.project_add))
            }
        }
        Button(onClick = onLog, enabled = canLog, modifier = Modifier.fillMaxWidth().testTag("project-hub-add-hours")) {
            Icon(painterResource(Res.drawable.clock_outline), null)
            Spacer(Modifier.width(spacing.small))
            Text(stringResource(Res.string.month_add_hours))
        }
    }
}

@Composable
private fun ProjectHubRow(
    project: StoredProject,
    linkedName: String?,
    syncIndicator: SharedWorkSyncIndicator?,
    onLog: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    val spacing = MaterialTheme.timnorSpacing
    OutlinedCard(Modifier.fillMaxWidth().testTag("project-hub-row-${project.id}")) {
        Row(
            Modifier.fillMaxWidth().padding(start = spacing.medium, top = spacing.small, bottom = spacing.small),
            horizontalArrangement = Arrangement.spacedBy(spacing.extraSmall),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(project.name, style = MaterialTheme.typography.titleMedium)
                WorkProjectMetadata(project, linkedName, syncIndicator)
            }
            IconButton(onClick = onLog, modifier = Modifier.testTag("project-hub-log-${project.id}")) {
                Icon(painterResource(Res.drawable.clock_add), stringResource(Res.string.work_add_for_project, project.name),
                    tint = MaterialTheme.colorScheme.primary)
            }
            Box {
                IconButton(onClick = { menu = true }) {
                    Icon(painterResource(Res.drawable.project_more_24), stringResource(Res.string.project_hub_actions, project.name))
                }
                DropdownMenu(menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(text = { Text(stringResource(Res.string.edit)) }, onClick = { menu = false; onEdit() })
                    DropdownMenuItem(text = { Text(stringResource(Res.string.delete)) }, onClick = { menu = false; confirmDelete = true })
                }
            }
        }
    }
    if (confirmDelete) AlertDialog(
        onDismissRequest = { confirmDelete = false },
        title = { Text(stringResource(Res.string.delete_project_title)) },
        text = { Text(stringResource(Res.string.delete_project_confirmation)) },
        confirmButton = { TextButton(onClick = { confirmDelete = false; onDelete() }) {
            Text(stringResource(Res.string.delete), color = MaterialTheme.colorScheme.error)
        } },
        dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(stringResource(Res.string.cancel)) } },
    )
}
