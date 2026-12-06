package no.timnor.app.shared.features.root.presentation.home.new_work

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Alignment
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.Month
import no.timnor.app.shared.data.persistence.StoredProject
import no.timnor.app.shared.features.shared_hours.domain.PlannorTaskOption
import no.timnor.app.core.repository.SharedWorkSyncIndicator
import no.timnor.app.shared.features.shared_hours.presentation.SharedWorkSyncLabel
import no.timnor.app.shared.domain.work.WeeklyWorkSchedule
import no.timnor.app.shared.domain.work.plannedWorkDays
import no.timnor.app.shared.domain.work.formatWorkDateInput
import no.timnor.app.shared.features.root.presentation.newProject.components.ProjectSelector
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.project_add
import no.timnor.app.shared.generated.resources.calendar_month_april
import no.timnor.app.shared.generated.resources.calendar_month_august
import no.timnor.app.shared.generated.resources.calendar_month_december
import no.timnor.app.shared.generated.resources.calendar_month_february
import no.timnor.app.shared.generated.resources.calendar_month_january
import no.timnor.app.shared.generated.resources.calendar_month_july
import no.timnor.app.shared.generated.resources.calendar_month_june
import no.timnor.app.shared.generated.resources.calendar_month_march
import no.timnor.app.shared.generated.resources.calendar_month_may
import no.timnor.app.shared.generated.resources.calendar_month_november
import no.timnor.app.shared.generated.resources.calendar_month_october
import no.timnor.app.shared.generated.resources.calendar_month_september
import no.timnor.app.shared.generated.resources.home_weekday_friday
import no.timnor.app.shared.generated.resources.home_weekday_monday
import no.timnor.app.shared.generated.resources.home_weekday_saturday
import no.timnor.app.shared.generated.resources.home_weekday_sunday
import no.timnor.app.shared.generated.resources.home_weekday_thursday
import no.timnor.app.shared.generated.resources.home_weekday_tuesday
import no.timnor.app.shared.generated.resources.home_weekday_wednesday
import no.timnor.app.shared.generated.resources.work_date_header
import no.timnor.app.shared.generated.resources.work_period_range_label
import no.timnor.app.shared.generated.resources.work_period_single_date
import no.timnor.app.shared.generated.resources.work_project_hint
import no.timnor.app.shared.generated.resources.work_time_details
import no.timnor.app.shared.generated.resources.work_task_optional
import no.timnor.app.shared.generated.resources.work_title
import no.timnor.app.shared.ui.theme.timnorSpacing
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun WorkEntrySection(
    projects: List<StoredProject>,
    linkedPlannorProjectNames: Map<Int, String>,
    sharedProjectIndicators: Map<Int, SharedWorkSyncIndicator>,
    editingSyncIndicator: SharedWorkSyncIndicator?,
    selectedProjectId: Int?,
    onProjectSelected: (Int) -> Unit,
    onCreateProject: () -> Unit,
    taskOptions: List<PlannorTaskOption>,
    selectedTaskId: Int?,
    onTaskSelected: (Int?) -> Unit,
    date: String,
    onDateChange: (String) -> Unit,
    startTime: String,
    onStartTimeChange: (String) -> Unit,
    endTime: LocalTime?,
    onEndTimeChange: (Int, Int) -> Unit,
    hours: String,
    minutes: String,
    description: String,
    onDescriptionChange: (String) -> Unit,
    isEditing: Boolean,
    canSave: Boolean,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onSubmitPeriod: (List<LocalDate>) -> Unit,
    onOpenDurationPicker: () -> Unit,
) {
    var periodRegistration by remember { mutableStateOf(false) }
    val periodRangeState = androidx.compose.material3.rememberDateRangePickerState()
    val periodDates = periodDatesFromMillis(
        periodRangeState.selectedStartDateMillis,
        periodRangeState.selectedEndDateMillis,
    )
    val selectedProject = projects.firstOrNull { it.id == selectedProjectId }
    val plannedDays = remember(periodRegistration, periodDates, selectedProject) {
        if (periodRegistration && selectedProject != null) {
            plannedWorkDays(periodDates, selectedProject.weeklySchedule ?: WeeklyWorkSchedule.Default)
        } else {
            emptyList()
        }
    }
    val dateHeader = PeriodHeader(periodRegistration, date, periodDates)

    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.small)) {
        Text(stringResource(Res.string.work_title), style = MaterialTheme.typography.titleLarge)
        if (dateHeader.isNotBlank()) {
            Text(dateHeader, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        editingSyncIndicator?.let { SharedWorkSyncLabel(it) }
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(Res.string.work_project_hint), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
            TextButton(onClick = onCreateProject) { Text(stringResource(Res.string.project_add)) }
        }
        ProjectSelector(
            projects = projects,
            linkedPlannorProjectNames = linkedPlannorProjectNames,
            sharedProjectIndicators = sharedProjectIndicators,
            selectedProjectId = selectedProjectId,
            onProjectSelected = onProjectSelected,
        )
        if (!periodRegistration && taskOptions.isNotEmpty()) {
            WorkTaskSelector(taskOptions, selectedTaskId, onTaskSelected)
        }
        Text(stringResource(Res.string.work_time_details), style = MaterialTheme.typography.labelLarge)
        WorkPeriodRegistrationSwitch(
            enabled = periodRegistration,
            onEnabledChange = { periodRegistration = it },
        )
        WorkEntryManualFields(
            date = date,
            onDateChange = onDateChange,
            startTime = startTime,
            onStartTimeChange = onStartTimeChange,
            endTime = endTime,
            onEndTimeChange = onEndTimeChange,
            hours = hours,
            minutes = minutes,
            periodRegistration = periodRegistration,
            isEditing = isEditing,
            onOpenDurationPicker = onOpenDurationPicker,
        )
        WorkPeriodRegistration(
            enabled = periodRegistration,
            rangeState = periodRangeState,
        )
        WorkEntryDescriptionField(
            value = description,
            onValueChange = onDescriptionChange,
        )
        WorkEntryActions(
            isEditing = isEditing,
            periodRegistration = periodRegistration,
            periodDates = periodDates,
            hasSelectedProject = selectedProject != null,
            hasScheduledDays = plannedDays.isNotEmpty(),
            canSave = canSave,
            onSave = onSave,
            onDelete = onDelete,
            onSubmitPeriod = onSubmitPeriod,
        )
    }
}

@Composable
private fun WorkTaskSelector(
    tasks: List<PlannorTaskOption>,
    selectedTaskId: Int?,
    onTaskSelected: (Int?) -> Unit,
) {
    var expanded by remember(selectedTaskId, tasks) { mutableStateOf(false) }
    val selectedTask = tasks.firstOrNull { it.taskId == selectedTaskId }
    Column {
        Text(
            stringResource(Res.string.work_task_optional),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        androidx.compose.foundation.layout.Box {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
            ) {
                Text(selectedTask?.headline ?: stringResource(Res.string.work_task_optional))
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(Res.string.work_task_optional)) },
                    onClick = { onTaskSelected(null); expanded = false },
                )
                tasks.forEach { task ->
                    DropdownMenuItem(
                        text = { Text(task.headline) },
                        onClick = { onTaskSelected(task.taskId); expanded = false },
                    )
                }
            }
        }
    }
}

@Composable
private fun PeriodHeader(
    periodRegistration: Boolean,
    date: String,
    periodDates: List<LocalDate>,
): String = when {
    !periodRegistration -> localizedWorkDateHeader(date)
    periodDates.isEmpty() -> ""
    periodDates.size == 1 -> stringResource(
        Res.string.work_period_single_date,
        localizedWorkDateHeader(periodDates.single().toString()),
    )
    else -> stringResource(
        Res.string.work_period_range_label,
        formatWorkDateInput(periodDates.first().toString()),
        formatWorkDateInput(periodDates.last().toString()),
    )
}

@Composable
private fun localizedWorkDateHeader(isoDate: String): String {
    val date = runCatching { LocalDate.parse(isoDate) }.getOrNull() ?: return isoDate
    val weekdayResource = fullWeekdayResource(date.dayOfWeek.ordinal)
    val monthResource = when (date.month) {
        Month.JANUARY -> Res.string.calendar_month_january
        Month.FEBRUARY -> Res.string.calendar_month_february
        Month.MARCH -> Res.string.calendar_month_march
        Month.APRIL -> Res.string.calendar_month_april
        Month.MAY -> Res.string.calendar_month_may
        Month.JUNE -> Res.string.calendar_month_june
        Month.JULY -> Res.string.calendar_month_july
        Month.AUGUST -> Res.string.calendar_month_august
        Month.SEPTEMBER -> Res.string.calendar_month_september
        Month.OCTOBER -> Res.string.calendar_month_october
        Month.NOVEMBER -> Res.string.calendar_month_november
        Month.DECEMBER -> Res.string.calendar_month_december
    }
    return stringResource(
        Res.string.work_date_header,
        stringResource(weekdayResource),
        date.day.toString().padStart(2, '0'),
        stringResource(monthResource),
    )
}

internal fun fullWeekdayResource(ordinal: Int) = when (ordinal) {
    0 -> Res.string.home_weekday_monday
    1 -> Res.string.home_weekday_tuesday
    2 -> Res.string.home_weekday_wednesday
    3 -> Res.string.home_weekday_thursday
    4 -> Res.string.home_weekday_friday
    5 -> Res.string.home_weekday_saturday
    else -> Res.string.home_weekday_sunday
}
