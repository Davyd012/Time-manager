package no.timnor.app.shared.features.root.presentation.home.new_work

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import no.timnor.app.shared.domain.work.manualWorkDurationSeconds
import no.timnor.app.shared.generated.resources.*
import no.timnor.app.shared.ui.theme.timnorSpacing
import org.jetbrains.compose.resources.stringResource

internal const val MAX_WORK_DURATION_HOURS = 24

@Composable
internal fun WorkDurationDialog(
    initialHours: String,
    initialMinutes: String,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit,
) {
    WorkHoursMinutesPicker(
        initialHours = initialHours.toIntOrNull() ?: 0,
        initialMinutes = initialMinutes.toIntOrNull() ?: 0,
        title = stringResource(Res.string.duration_custom),
        onDismiss = onDismiss,
        onConfirm = onConfirm,
        showDurationPresets = true,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun WorkHoursMinutesPicker(
    initialHours: Int,
    initialMinutes: Int,
    title: String,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit,
    isStartTime: Boolean = false,
    showDurationPresets: Boolean = false,
) {
    val maxHours = if (isStartTime) 23 else MAX_WORK_DURATION_HOURS
    var hours by rememberSaveable { mutableStateOf(initialHours.coerceIn(0, maxHours).toString()) }
    var minutes by rememberSaveable {
        mutableStateOf(if (!isStartTime && initialHours >= MAX_WORK_DURATION_HOURS) "0" else initialMinutes.coerceIn(0, 59).toString())
    }
    var manual by rememberSaveable { mutableStateOf(false) }
    val h = hours.toIntOrNull()
    val m = minutes.toIntOrNull()
    val representable = h != null && h in 0..maxHours && m != null && m in 0..59 &&
        (h < MAX_WORK_DURATION_HOURS || m == 0)
    val valid = representable && (isStartTime || manualWorkDurationSeconds(h, m) != null)

    Column(
        modifier = Modifier.fillMaxWidth().testTag("duration-picker-content").imePadding().navigationBarsPadding()
            .padding(horizontal = MaterialTheme.timnorSpacing.medium),
    ) {
      Column(
        modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())
            .padding(top = MaterialTheme.timnorSpacing.medium),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.small),
      ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.small, Alignment.End),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
            OutlinedButton(onClick = {
                if (manual && !representable) {
                    val adjustedHours = (h ?: 0).coerceIn(0, maxHours)
                    hours = adjustedHours.toString()
                    minutes = (if (adjustedHours == MAX_WORK_DURATION_HOURS) 0 else (m ?: 0).coerceIn(0, 59)).toString()
                }
                manual = !manual
            },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
                modifier = Modifier.testTag("duration-manual-toggle")) {
                Text(stringResource(if (manual) Res.string.duration_wheels else Res.string.duration_manual))
            }
        }
        if (manual) {
            Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.small)) {
                DurationInput(hours, { hours = it }, stringResource(Res.string.work_hours_hint), Modifier.weight(1f).testTag("duration-hours-input"), !representable)
                DurationInput(minutes, { minutes = it }, stringResource(Res.string.work_minutes_hint), Modifier.weight(1f).testTag("duration-minutes-input"), !representable)
            }
        } else {
            WorkHoursMinutesWheels(
                hours = h ?: 0, minutes = m ?: 0, maxHours = maxHours,
                padValues = isStartTime,
                onHoursChange = { hours = it.toString(); if (it == MAX_WORK_DURATION_HOURS) minutes = "0" },
                onMinutesChange = { minutes = it.toString() },
            )
        }
        if (!valid) {
            Text(
                stringResource(if (isStartTime) Res.string.project_start_invalid else Res.string.duration_invalid),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        if (showDurationPresets) FlowRow(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.small)) {
            listOf(0 to 30, 1 to 0, 2 to 0, 4 to 0).forEach { (presetHours, presetMinutes) ->
                val label = if (presetHours == 0) stringResource(Res.string.duration_minutes_short, presetMinutes)
                    else stringResource(Res.string.duration_hours_short, presetHours)
                FilterChip(
                    selected = h == presetHours && m == presetMinutes,
                    onClick = { hours = presetHours.toString(); minutes = presetMinutes.toString() },
                    modifier = Modifier.testTag("duration-preset-${presetHours * 60 + presetMinutes}"),
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        labelColor = MaterialTheme.colorScheme.onSurface,
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                )
            }
        }
      }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.small, Alignment.End),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onDismiss, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)) { Text(stringResource(Res.string.cancel)) }
            Button(onClick = { onConfirm(h!!, m!!) }, enabled = valid,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer),
                modifier = Modifier.testTag("duration-confirm")) {
                Text(stringResource(if (showDurationPresets) Res.string.duration_use else Res.string.done))
            }
        }
        Spacer(Modifier.height(MaterialTheme.timnorSpacing.small))
    }
}

@Composable
private fun DurationInput(value: String, onChange: (String) -> Unit, label: String, modifier: Modifier, error: Boolean) {
    OutlinedTextField(
        value = value,
        onValueChange = { if (it.length <= 6 && it.all { char -> char in '0'..'9' }) onChange(it) },
        label = { Text(label) }, singleLine = true, isError = error,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedLabelColor = MaterialTheme.colorScheme.onSurface,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            cursorColor = MaterialTheme.colorScheme.onSurface,
        ),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = modifier,
    )
}
