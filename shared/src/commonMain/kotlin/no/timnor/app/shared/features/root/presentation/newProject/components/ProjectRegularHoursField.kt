package no.timnor.app.shared.features.root.presentation.newProject.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import no.timnor.app.shared.domain.work.RegularWorkHours
import no.timnor.app.shared.domain.work.WeeklyWorkSchedule
import no.timnor.app.shared.domain.work.defaultRegularWorkHours
import no.timnor.app.shared.features.root.presentation.home.new_work.WorkDurationDialog
import no.timnor.app.shared.features.root.presentation.home.new_work.WorkTimePickerDialog
import no.timnor.app.shared.features.root.presentation.home.new_work.fullWeekdayResource
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.project_regular_hours
import no.timnor.app.shared.generated.resources.project_regular_hours_hide
import no.timnor.app.shared.generated.resources.project_regular_start
import no.timnor.app.shared.generated.resources.project_regular_duration
import no.timnor.app.shared.ui.theme.timnorSpacing
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ProjectRegularHoursField(
    schedule: WeeklyWorkSchedule,
    onChange: (weekday: Int, hours: RegularWorkHours?) -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Column {
        TextButton(onClick = { expanded = !expanded }) {
            Text(stringResource(if (expanded) Res.string.project_regular_hours_hide else Res.string.project_regular_hours))
        }
        if (expanded) {
            for (weekday in 1..7) {
                RegularDayRow(weekday, schedule.days[weekday]) { hours -> onChange(weekday, hours) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RegularDayRow(
    weekday: Int,
    hours: RegularWorkHours?,
    onChange: (RegularWorkHours?) -> Unit,
) {
    var previousHours by remember { mutableStateOf<RegularWorkHours?>(null) }
    var showStart by rememberSaveable { mutableStateOf(false) }
    var showDuration by rememberSaveable { mutableStateOf(false) }
    val toggle: (Boolean) -> Unit = { enabled ->
        if (enabled) {
            onChange(previousHours ?: defaultRegularWorkHours(weekday))
        } else {
            previousHours = hours
            onChange(null)
        }
    }
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                .toggleable(hours != null, role = Role.Switch, onValueChange = toggle),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(fullWeekdayResource(weekday - 1)), style = MaterialTheme.typography.bodyLarge)
            Switch(checked = hours != null, onCheckedChange = null)
        }
        if (hours != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.small)) {
                TextButton(onClick = { showStart = true }, modifier = Modifier.weight(1f)) {
                    Text(stringResource(Res.string.project_regular_start, hours.startTime.toString()))
                }
                TextButton(onClick = { showDuration = true }, modifier = Modifier.weight(1f)) {
                    Text(stringResource(Res.string.project_regular_duration, hours.durationMinutes / 60, hours.durationMinutes % 60))
                }
            }
            if (showStart) {
                WorkTimePickerDialog(
                    initialHour = hours.startTime.hour,
                    initialMinute = hours.startTime.minute,
                    onDismiss = { showStart = false },
                    onConfirm = { hour, minute ->
                        onChange(hours.copy(startMinute = hour * 60 + minute))
                        showStart = false
                    },
                )
            }
            if (showDuration) {
                ModalBottomSheet(
                    onDismissRequest = { showDuration = false },
                    sheetState = rememberBottomSheetState(
                        initialValue = SheetValue.Hidden,
                        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
                    ),
                    sheetGesturesEnabled = false,
                    dragHandle = null,
                ) {
                    WorkDurationDialog(
                        initialHours = (hours.durationMinutes / 60).toString(),
                        initialMinutes = (hours.durationMinutes % 60).toString(),
                        onDismiss = { showDuration = false },
                        onConfirm = { hour, minute ->
                            onChange(hours.copy(durationMinutes = hour * 60 + minute))
                            showDuration = false
                        },
                    )
                }
            }
        }
    }
}
