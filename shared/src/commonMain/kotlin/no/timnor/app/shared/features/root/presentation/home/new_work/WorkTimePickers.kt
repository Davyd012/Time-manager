package no.timnor.app.shared.features.root.presentation.home.new_work

import androidx.compose.runtime.Composable

@Composable
internal expect fun WorkTimePickerDialog(
    title: String,
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit,
)

@Composable
internal expect fun WorkHoursMinutesWheels(
    hours: Int,
    minutes: Int,
    maxHours: Int,
    padValues: Boolean,
    onHoursChange: (Int) -> Unit,
    onMinutesChange: (Int) -> Unit,
)
