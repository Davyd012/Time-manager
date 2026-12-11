package no.timnor.app.shared.features.root.presentation.home.new_work

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import no.timnor.app.shared.generated.resources.*
import no.timnor.app.shared.ui.theme.timnorSpacing
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal actual fun WorkTimePickerDialog(
    title: String,
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit,
) {
    val pickerState = androidx.compose.material3.rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = true,
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onConfirm(pickerState.hour, pickerState.minute) }) {
                Text(stringResource(Res.string.done))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel)) }
        },
        text = { TimePicker(state = pickerState) },
    )
}

@Composable
internal actual fun WorkHoursMinutesWheels(
    hours: Int,
    minutes: Int,
    maxHours: Int,
    padValues: Boolean,
    onHoursChange: (Int) -> Unit,
    onMinutesChange: (Int) -> Unit,
) {
    val hoursLabel = stringResource(Res.string.work_hours_hint)
    val minutesLabel = stringResource(Res.string.work_minutes_hint)
    val minuteMaximum = if (hours == MAX_WORK_DURATION_HOURS) 0 else 59
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth()) {
            Text(hoursLabel, Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelLarge)
            Text(minutesLabel, Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelLarge)
        }
        Row(Modifier.fillMaxWidth()) {
            DurationStepButton(hoursLabel, false, hours > 0, { onHoursChange((hours - 1).coerceAtLeast(0)) }, Modifier.weight(1f))
            DurationStepButton(minutesLabel, false, minutes > 0, { onMinutesChange((minutes - 1).coerceAtLeast(0)) }, Modifier.weight(1f))
        }
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.small)) {
                Box(Modifier.weight(1f).height(48.dp).background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.medium))
                Box(Modifier.weight(1f).height(48.dp).background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.medium))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.small)) {
                DurationWheel(hours, maxHours, onHoursChange, Modifier.weight(1f), "duration-hours-wheel", padValues)
                key(minuteMaximum) {
                    DurationWheel(minutes, minuteMaximum, onMinutesChange, Modifier.weight(1f), "duration-minutes-wheel", padValues)
                }
            }
        }
        Row(Modifier.fillMaxWidth()) {
            DurationStepButton(hoursLabel, true, hours < maxHours, { onHoursChange((hours + 1).coerceAtMost(maxHours)) }, Modifier.weight(1f))
            DurationStepButton(minutesLabel, true, minutes < minuteMaximum, { onMinutesChange((minutes + 1).coerceAtMost(minuteMaximum)) }, Modifier.weight(1f))
        }
    }
}

@Composable
private fun DurationStepButton(label: String, increase: Boolean, enabled: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val description = stringResource(if (increase) Res.string.duration_increase else Res.string.duration_decrease, label)
    TextButton(onClick = onClick, enabled = enabled,
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant),
        modifier = modifier.semantics { contentDescription = description }) {
        Text(if (increase) "⌄" else "⌃", style = MaterialTheme.typography.titleLarge)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DurationWheel(
    value: Int,
    maximum: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier,
    testTag: String,
    padValues: Boolean,
) {
    val safeValue = value.coerceIn(0, maximum)
    val state = rememberLazyListState(initialFirstVisibleItemIndex = safeValue)
    val currentOnChange by rememberUpdatedState(onChange)
    val currentValue by rememberUpdatedState(safeValue)
    val haptics = LocalHapticFeedback.current
    val centeredValue by remember(state, maximum) {
        derivedStateOf {
            val layout = state.layoutInfo
            val center = (layout.viewportStartOffset + layout.viewportEndOffset) / 2
            layout.visibleItemsInfo.minByOrNull { kotlin.math.abs(it.offset + it.size / 2 - center) }
                ?.index?.minus(1)?.coerceIn(0, maximum)
        }
    }
    LaunchedEffect(safeValue) {
        if (!state.isScrollInProgress && centeredValue != safeValue) state.scrollToItem(safeValue)
    }
    LaunchedEffect(state) {
        snapshotFlow { state.isScrollInProgress }.distinctUntilChanged().filter { !it }.collect {
            val selected = centeredValue ?: return@collect
            if (selected != currentValue) {
                currentOnChange(selected)
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }
    }
        LazyColumn(
            state = state, flingBehavior = rememberSnapFlingBehavior(state),
            modifier = modifier.height(144.dp).testTag(testTag), horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            items(maximum + 3) { index ->
                val number = index - 1
                if (number !in 0..maximum) Spacer(Modifier.height(48.dp))
                else {
                    val selected = number == (if (state.isScrollInProgress) centeredValue else safeValue)
                    Box(Modifier.fillMaxWidth().height(48.dp).clickable { onChange(number) }, contentAlignment = Alignment.Center) {
                        Text(number.toString().padStart(if (padValues) 2 else 1, '0'),
                            style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center,
                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
}
