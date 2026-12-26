package no.timnor.app.shared.features.root.presentation.home.new_work

import androidx.compose.runtime.Composable
import no.timnor.app.shared.features.root.domain.TimnorHomeUiState
import no.timnor.app.shared.features.root.domain.TimnorHomeViewModel

/** One editor binding for both calendar and project shortcuts. */
@Composable
internal fun BoundWorkEntrySheet(
    state: TimnorHomeUiState,
    viewModel: TimnorHomeViewModel,
    onClose: () -> Unit,
) {
    WorkEntrySheet(
        state = state,
        linkedPlannorProjectNames = state.linkedPlannorProjectNames,
        onUpdateWorkDate = viewModel::updateWorkDate,
        onUpdateWorkStartTime = viewModel::updateWorkStartTime,
        onUpdateWorkEndTime = viewModel::updateWorkEndTime,
        onUpdateWorkDuration = viewModel::updateWorkDuration,
        onUpdateWorkDescription = viewModel::updateWorkDescription,
        onSelectWorkProject = viewModel::selectWorkProject,
        onBeginProject = viewModel::cancelProjectEdit,
        onProjectNameChange = viewModel::updateProjectName,
        onProjectDescriptionChange = viewModel::updateProjectDescription,
        onProjectHourlyRateChange = viewModel::updateProjectHourlyRate,
        onProjectWeekendRateChange = viewModel::updateProjectWeekendRate,
        onRegularHoursChange = viewModel::updateRegularHours,
        onSaveProject = viewModel::saveProjectForWork,
        onCancelProject = viewModel::cancelProjectEdit,
        onSelectPlannorTask = viewModel::selectPlannorTask,
        onSubmit = { move ->
            viewModel.submitManualWork(move) { saved ->
                if (saved) onClose()
            }
        },
        onDelete = { confirmed, onResult ->
            val editingWork = state.works.firstOrNull { it.id == state.editingWorkId }
            if (editingWork == null) {
                onResult(true)
            } else {
                viewModel.deleteWork(editingWork, onResult, sharedDeletionConfirmed = confirmed)
            }
        },
        onSubmitPeriod = { dates ->
            viewModel.submitManualWorkPeriod(dates) { saved ->
                if (saved) onClose()
            }
        },
        onCancel = {
            onClose()
            viewModel.cancelWorkEdit()
        },
        onDismiss = {
            onClose()
            viewModel.cancelWorkEdit()
        },
        showDragHandle = true,
    )
}
