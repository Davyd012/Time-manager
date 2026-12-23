package no.timnor.app.shared.features.root.presentation.home.new_work

import no.timnor.app.shared.data.persistence.WorkProjectMove
import no.timnor.app.shared.generated.resources.invalid_hourly_rate
import no.timnor.app.shared.generated.resources.move_work_wait_pending
import no.timnor.app.shared.features.root.presentation.forms.Confirmation
import no.timnor.app.shared.features.root.presentation.forms.draftKey
import no.timnor.app.shared.features.root.presentation.forms.rememberDraftExitGuard
import androidx.compose.material3.SheetValue
import no.timnor.app.shared.generated.resources.work_form_close
import no.timnor.app.shared.generated.resources.delete_work_confirmation
import no.timnor.app.shared.generated.resources.work_entry_help
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import no.timnor.app.shared.domain.work.RegularWorkHours
import no.timnor.app.shared.domain.work.manualWorkDurationSeconds
import no.timnor.app.shared.features.root.domain.TimnorHomeUiState
import no.timnor.app.shared.features.root.domain.TimnorHomeError
import no.timnor.app.shared.features.root.presentation.newProject.components.ProjectEditorSheet
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.invalid_project
import no.timnor.app.shared.generated.resources.invalid_work
import no.timnor.app.shared.generated.resources.storage_error
import no.timnor.app.shared.generated.resources.stopwatch_project_locked
import no.timnor.app.shared.generated.resources.delete_work_title
import no.timnor.app.shared.generated.resources.delete_shared_work_confirmation
import no.timnor.app.shared.generated.resources.delete
import no.timnor.app.shared.generated.resources.cancel
import no.timnor.app.shared.ui.theme.timnorSpacing
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun WorkEntrySheet(
    state: TimnorHomeUiState,
    linkedPlannorProjectNames: Map<Int, String> = emptyMap(),
    onUpdateWorkDate: (String) -> Unit,
    onUpdateWorkStartTime: (String) -> Unit,
    onUpdateWorkEndTime: (Int, Int) -> Unit,
    onUpdateWorkDuration: (Int, Int) -> Unit,
    onUpdateWorkDescription: (String) -> Unit,
    onSelectWorkProject: (Int) -> Unit,
    onBeginProject: () -> Unit,
    onProjectNameChange: (String) -> Unit,
    onProjectDescriptionChange: (String) -> Unit,
    onProjectHourlyRateChange: (String?) -> Unit,
    onProjectWeekendRateChange: (String?) -> Unit,
    onRegularHoursChange: (Int, RegularWorkHours?) -> Unit,
    onSaveProject: ((Boolean) -> Unit) -> Unit,
    onCancelProject: () -> Unit,
    onSelectPlannorTask: (Int?) -> Unit,
    onSubmit: (WorkProjectMove) -> Unit,
    onDelete: (Boolean, (Boolean) -> Unit) -> Unit,
    onSubmitPeriod: (List<LocalDate>) -> Unit,
    onCancel: () -> Unit,
    onDismiss: () -> Unit,
    showDragHandle: Boolean,
) {
    var confirmDeletion by remember(state.editingWorkId) { mutableStateOf(false) }
    var confirmedMove by remember(state.editingWorkId, state.workProjectId) { mutableStateOf<WorkProjectMove?>(null) }
    var deleting by remember { mutableStateOf(false) }
    var showProjectEditor by remember { mutableStateOf(false) }
    var showDurationPicker by rememberSaveable { mutableStateOf(false) }
    val isSharedWork = state.editingWorkId?.let { it in state.sharedWorkIds } == true
    val selectedProjectId = state.workProjectId?.takeIf { id -> state.projects.any { it.id == id } }
        ?: state.projects.firstOrNull()?.id
    val moveBlocked = state.pendingProjectMove != WorkProjectMove.NONE && state.editingWorkSyncIndicator != null
    val canSave = !moveBlocked && selectedProjectId != null &&
        runCatching { LocalDate.parse(state.workDate) }.isSuccess &&
        runCatching { LocalTime.parse(state.workStartTime) }.isSuccess &&
        manualWorkDurationSeconds(state.workHours.toIntOrNull(), state.workMinutes.toIntOrNull()) != null

    val exit = rememberDraftExitGuard(
        state.editingWorkId,
        draftKey(state.workDate, state.workStartTime, state.workEndTime, state.workHours, state.workMinutes,
            state.workDescription, selectedProjectId, state.selectedPlannorTaskId),
        onDismiss,
    )
    ModalBottomSheet(
        onDismissRequest = { if (!deleting) exit.requestClose() },
        sheetState = rememberModalBottomSheetState(
            confirmValueChange = { it != SheetValue.Hidden || (!deleting && exit.allowHide()) },
        ),
        dragHandle = if (showDragHandle) {
            { BottomSheetDefaults.DragHandle(modifier = Modifier.testTag(WORK_ENTRY_DRAG_HANDLE_TAG)) }
        } else {
            null
        },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = MaterialTheme.timnorSpacing.medium, vertical = MaterialTheme.timnorSpacing.small),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.medium),
        ) {
            TextButton(onClick = exit.requestClose, enabled = !deleting, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(Res.string.work_form_close))
            }
            if (state.editingWorkId == null) {
                Text(
                    stringResource(Res.string.work_entry_help),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            WorkEntrySection(
                projects = state.projects,
                linkedPlannorProjectNames = linkedPlannorProjectNames,
                sharedProjectIndicators = state.sharedWorkIndicatorsByProject,
                editingSyncIndicator = state.editingWorkSyncIndicator,
                selectedProjectId = selectedProjectId,
                onProjectSelected = onSelectWorkProject,
                onCreateProject = { onBeginProject(); showProjectEditor = true },
                taskOptions = state.linkedPlannorTasks,
                selectedTaskId = state.selectedPlannorTaskId,
                onTaskSelected = onSelectPlannorTask,
                date = state.workDate,
                onDateChange = onUpdateWorkDate,
                startTime = state.workStartTime,
                onStartTimeChange = onUpdateWorkStartTime,
                endTime = state.workEndTime,
                onEndTimeChange = onUpdateWorkEndTime,
                hours = state.workHours,
                minutes = state.workMinutes,
                description = state.workDescription,
                onDescriptionChange = onUpdateWorkDescription,
                isEditing = state.editingWorkId != null,
                canSave = canSave,
                onSave = {
                    when (state.pendingProjectMove) {
                        WorkProjectMove.TO_CLOUD, WorkProjectMove.TO_LOCAL -> confirmedMove = state.pendingProjectMove
                        else -> onSubmit(state.pendingProjectMove)
                    }
                },
                onDelete = { confirmDeletion = true },
                onSubmitPeriod = onSubmitPeriod,
                onOpenDurationPicker = { showDurationPicker = true },
            )
            if (moveBlocked) Text(stringResource(Res.string.move_work_wait_pending),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            WorkEntryError(state.error)
        }
    }
    if (showDurationPicker) {
        ModalBottomSheet(
            onDismissRequest = { showDurationPicker = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            sheetGesturesEnabled = false,
            containerColor = MaterialTheme.colorScheme.surface,
            dragHandle = null,
        ) {
            WorkDurationDialog(
                initialHours = state.workHours,
                initialMinutes = state.workMinutes,
                onDismiss = { showDurationPicker = false },
                onConfirm = { hours, minutes ->
                    onUpdateWorkDuration(hours, minutes)
                    showDurationPicker = false
                },
            )
        }
    }
    if (showProjectEditor) {
        ProjectEditorSheet(
            state = state,
            onProjectNameChange = onProjectNameChange,
            onProjectDescriptionChange = onProjectDescriptionChange,
            onProjectHourlyRateChange = onProjectHourlyRateChange,
            onProjectWeekendRateChange = onProjectWeekendRateChange,
            onRegularHoursChange = onRegularHoursChange,
            onSaveProject = onSaveProject,
            onDismiss = { showProjectEditor = false; onCancelProject() },
        )
    }
    exit.Confirmation()
    confirmedMove?.let { move ->
        WorkProjectMoveConfirmation(
            move = move,
            onDismiss = { confirmedMove = null },
            onConfirm = { confirmedMove = null; onSubmit(move) },
        )
    }
    if (confirmDeletion) {
        DeleteWorkConfirmation(
            shared = isSharedWork,
            deleting = deleting,
            onDismiss = { confirmDeletion = false },
            onDelete = {
                if (!deleting) {
                    deleting = true
                    onDelete(isSharedWork) { saved ->
                        deleting = false
                        confirmDeletion = false
                        if (saved) onCancel()
                    }
                }
            },
        )
    }
}

@Composable
private fun DeleteWorkConfirmation(shared: Boolean, deleting: Boolean, onDismiss: () -> Unit, onDelete: () -> Unit) {
    AlertDialog(
        onDismissRequest = { if (!deleting) onDismiss() },
        title = { Text(stringResource(Res.string.delete_work_title)) },
        text = { Text(stringResource(if (shared) Res.string.delete_shared_work_confirmation else Res.string.delete_work_confirmation)) },
        confirmButton = {
            TextButton(onClick = onDelete, enabled = !deleting) {
                Text(stringResource(Res.string.delete), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !deleting) { Text(stringResource(Res.string.cancel)) }
        },
    )
}

@Composable
private fun WorkEntryError(error: TimnorHomeError?) {
    if (error == null) return
    Text(
        text = stringResource(when (error) {
            TimnorHomeError.INVALID_PROJECT -> Res.string.invalid_project
            TimnorHomeError.INVALID_HOURLY_RATE -> Res.string.invalid_hourly_rate
            TimnorHomeError.INVALID_WORK -> Res.string.invalid_work
            TimnorHomeError.STORAGE -> Res.string.storage_error
            TimnorHomeError.ACTIVE_STOPWATCH_PROJECT -> Res.string.stopwatch_project_locked
        }),
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.testTag("work-entry-error"),
    )
}

internal const val WORK_ENTRY_DRAG_HANDLE_TAG = "work-entry-sheet-drag-handle"
