package no.timnor.app.shared.features.root.presentation.stopwatch.components

import no.timnor.app.shared.features.root.presentation.newProject.components.ProjectHourlyRateLabel
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import no.timnor.app.shared.data.persistence.StoredProject
import no.timnor.app.core.repository.SharedWorkSyncIndicator
import no.timnor.app.shared.features.shared_hours.presentation.SharedWorkSyncLabel
import no.timnor.app.shared.features.root.domain.TimnorHomeError
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.delete
import no.timnor.app.shared.generated.resources.project_more_24
import no.timnor.app.shared.generated.resources.cancel
import no.timnor.app.shared.generated.resources.stopwatch_project_actions
import no.timnor.app.shared.generated.resources.delete_project_title
import no.timnor.app.shared.generated.resources.stopwatch_delete_named
import no.timnor.app.shared.generated.resources.done
import no.timnor.app.shared.generated.resources.edit
import no.timnor.app.shared.generated.resources.icon_add
import no.timnor.app.shared.generated.resources.no_projects
import no.timnor.app.shared.generated.resources.project_add
import no.timnor.app.shared.generated.resources.project_picker_title
import no.timnor.app.shared.generated.resources.plannor_linked_project_label
import no.timnor.app.shared.generated.resources.storage_error
import no.timnor.app.shared.generated.resources.stopwatch_project_locked
import no.timnor.app.shared.ui.theme.timnorSpacing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StopwatchProjectPickerSheet(
    projects: List<StoredProject>,
    selectedProjectId: Int,
    linkedPlannorProjectNames: Map<Int, String> = emptyMap(),
    sharedProjectIndicators: Map<Int, SharedWorkSyncIndicator> = emptyMap(),
    error: TimnorHomeError?,
    onSelectProject: (Int) -> Unit,
    onEditProject: (StoredProject) -> Unit,
    onDeleteProject: (StoredProject, (Boolean) -> Unit) -> Unit,
    onCreateProject: () -> Unit,
    onDismiss: () -> Unit,
) {
    var pendingDelete by remember { mutableStateOf<StoredProject?>(null) }
    var deleting by remember { mutableStateOf(false) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        ),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = MaterialTheme.timnorSpacing.medium),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.small),
        ) {
            Text(stringResource(Res.string.project_picker_title), style = MaterialTheme.typography.headlineSmall)
            if (projects.isEmpty()) {
                Text(stringResource(Res.string.no_projects), style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = MaterialTheme.timnorSpacing.extraLarge * 12),
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.small),
                ) {
                    items(projects, key = StoredProject::id) { project ->
                        StopwatchProjectRow(
                            project = project,
                            selected = project.id == selectedProjectId,
                            linkedPlannorProjectName = linkedPlannorProjectNames[project.id],
                            sharedWorkIndicator = sharedProjectIndicators[project.id],
                            onSelect = { onSelectProject(project.id) },
                            onEdit = { onEditProject(project) },
                            onDelete = { if (!deleting) pendingDelete = project },
                        )
                    }
                }
            }
            if (error == TimnorHomeError.STORAGE || error == TimnorHomeError.ACTIVE_STOPWATCH_PROJECT) {
                Text(
                    stringResource(
                        if (error == TimnorHomeError.STORAGE) Res.string.storage_error
                        else Res.string.stopwatch_project_locked,
                    ),
                    color = MaterialTheme.colorScheme.error,
                )
            }
            HorizontalDivider()
            TextButton(
                onClick = onCreateProject,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.textButtonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ),
            ) {
                Icon(painterResource(Res.drawable.icon_add), contentDescription = null)
                Spacer(Modifier.width(MaterialTheme.timnorSpacing.small))
                Text(stringResource(Res.string.project_add))
            }
        }
    }
    pendingDelete?.let { project ->
        AlertDialog(
            onDismissRequest = { if (!deleting) pendingDelete = null },
            title = { Text(stringResource(Res.string.delete_project_title)) },
            text = { Text(stringResource(Res.string.stopwatch_delete_named, project.name)) },
            dismissButton = {
                TextButton(enabled = !deleting, onClick = { pendingDelete = null }) {
                    Text(stringResource(Res.string.cancel))
                }
            },
            confirmButton = {
                TextButton(enabled = !deleting, onClick = {
                    if (!deleting) {
                        deleting = true
                        onDeleteProject(project) {
                            deleting = false
                            pendingDelete = null
                        }
                    }
                }) { Text(stringResource(Res.string.delete), color = MaterialTheme.colorScheme.error) }
            },
        )
    }
}

@Composable
private fun StopwatchProjectRow(
    project: StoredProject,
    selected: Boolean,
    linkedPlannorProjectName: String?,
    sharedWorkIndicator: SharedWorkSyncIndicator?,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val actionsLabel = stringResource(Res.string.stopwatch_project_actions, project.name)
    var actionsOpen by remember(project.id) { mutableStateOf(false) }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.small,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                onClick = onSelect,
                modifier = Modifier.weight(1f).testTag("stopwatch-project-${project.id}")
                    .semantics { this.selected = selected },
                color = androidx.compose.ui.graphics.Color.Transparent,
            ) {
                Row(
                    Modifier.padding(MaterialTheme.timnorSpacing.medium),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.small),
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(project.name, style = MaterialTheme.typography.bodyLarge,
                            maxLines = 2, overflow = TextOverflow.Ellipsis)
                        ProjectHourlyRateLabel(project.hourlyRateOre)
                        linkedPlannorProjectName?.let {
                            Text(stringResource(Res.string.plannor_linked_project_label, it),
                                style = MaterialTheme.typography.bodySmall)
                        }
                        sharedWorkIndicator?.let { SharedWorkSyncLabel(it) }
                    }
                    if (selected) Icon(painterResource(Res.drawable.done), contentDescription = null)
                }
            }
            Box {
                IconButton(onClick = { actionsOpen = true }, modifier = Modifier.semantics {
                    contentDescription = actionsLabel
                }) { Icon(painterResource(Res.drawable.project_more_24), contentDescription = null) }
                DropdownMenu(expanded = actionsOpen, onDismissRequest = { actionsOpen = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.edit)) },
                        leadingIcon = { Icon(painterResource(Res.drawable.edit), contentDescription = null) },
                        onClick = { actionsOpen = false; onEdit() },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.delete), color = MaterialTheme.colorScheme.error) },
                        leadingIcon = { Icon(painterResource(Res.drawable.delete), contentDescription = null) },
                        onClick = { actionsOpen = false; onDelete() },
                    )
                }
            }
        }
    }
}
