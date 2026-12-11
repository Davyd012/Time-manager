package no.timnor.app.shared.features.root.presentation.home.new_work

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitInteropInteractionMode
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCSignatureOverride
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.cancel
import no.timnor.app.shared.generated.resources.done
import no.timnor.app.shared.generated.resources.work_hours_hint
import no.timnor.app.shared.generated.resources.work_minutes_hint
import org.jetbrains.compose.resources.stringResource
import platform.Foundation.NSAttributedString
import platform.Foundation.create
import platform.UIKit.NSForegroundColorAttributeName
import platform.UIKit.UIColor
import platform.UIKit.UIPickerView
import platform.UIKit.UIPickerViewAccessibilityDelegateProtocol
import platform.UIKit.UIPickerViewDataSourceProtocol
import platform.darwin.NSObject

private const val HOURS_COMPONENT = 0L
private const val MINUTES_COMPONENT = 1L

@Composable
internal actual fun WorkTimePickerDialog(
    title: String,
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit,
) {
    var hour by remember { mutableIntStateOf(initialHour) }
    var minute by remember { mutableIntStateOf(initialMinute) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(title) },
        text = {
            WorkHoursMinutesWheels(
                hours = hour,
                minutes = minute,
                maxHours = 23,
                padValues = true,
                onHoursChange = { hour = it },
                onMinutesChange = { minute = it },
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(hour, minute) }) {
                Text(stringResource(Res.string.done))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel)) }
        },
    )
}

@OptIn(ExperimentalComposeUiApi::class, ExperimentalForeignApi::class)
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
    val color = MaterialTheme.colorScheme.onSurface
    val rowColor = remember(color) {
        UIColor(
            red = color.red.toDouble(),
            green = color.green.toDouble(),
            blue = color.blue.toDouble(),
            alpha = color.alpha.toDouble(),
        )
    }
    val coordinator = remember(maxHours, padValues, hoursLabel, minutesLabel) {
        WorkPickerCoordinator(maxHours, padValues, hoursLabel, minutesLabel, rowColor)
    }
    Column {
        Row(Modifier.fillMaxWidth()) {
            for (label in listOf(hoursLabel, minutesLabel)) {
                Text(
                    text = label,
                    modifier = Modifier.weight(1f),
                    color = color,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
        key(coordinator) {
            UIKitView(
                factory = {
                    UIPickerView().apply {
                        dataSource = coordinator
                        delegate = coordinator
                    }
                },
                modifier = Modifier.fillMaxWidth().height(216.dp),
                update = { picker ->
                    coordinator.onHoursChange = onHoursChange
                    coordinator.onMinutesChange = onMinutesChange
                    coordinator.update(picker, hours, minutes, rowColor)
                },
                properties = UIKitInteropProperties(
                    interactionMode = UIKitInteropInteractionMode.NonCooperative,
                    isNativeAccessibilityEnabled = true,
                    placedAsOverlay = true,
                ),
            )
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private class WorkPickerCoordinator(
    private val maxHours: Int,
    private val padValues: Boolean,
    private val hoursLabel: String,
    private val minutesLabel: String,
    private var rowColor: UIColor,
) : NSObject(), UIPickerViewDataSourceProtocol, UIPickerViewAccessibilityDelegateProtocol {
    private var selectedHour = 0
    private var selectedMinute = 0
    private var maxMinutes = 59
    var onHoursChange: (Int) -> Unit = {}
    var onMinutesChange: (Int) -> Unit = {}

    fun update(picker: UIPickerView, hours: Int, minutes: Int, color: UIColor) {
        val minuteLimit = if (hours == MAX_WORK_DURATION_HOURS) 0 else 59
        val refreshColor = rowColor != color
        val refreshMinutes = maxMinutes != minuteLimit
        rowColor = color
        maxMinutes = minuteLimit
        if (refreshColor) picker.reloadAllComponents()
        else if (refreshMinutes) picker.reloadComponent(MINUTES_COMPONENT)

        val hour = hours.coerceIn(0, maxHours)
        if (refreshColor || selectedHour != hour) {
            picker.selectRow(hour.toLong(), HOURS_COMPONENT, animated = false)
            selectedHour = hour
        }
        val minute = minutes.coerceIn(0, maxMinutes)
        if (refreshColor || refreshMinutes || selectedMinute != minute) {
            picker.selectRow(minute.toLong(), MINUTES_COMPONENT, animated = false)
            selectedMinute = minute
        }
    }

    override fun numberOfComponentsInPickerView(pickerView: UIPickerView): Long = 2

    @ObjCSignatureOverride
    override fun pickerView(pickerView: UIPickerView, numberOfRowsInComponent: Long): Long =
        if (numberOfRowsInComponent == HOURS_COMPONENT) maxHours + 1L else maxMinutes + 1L

    @ObjCSignatureOverride
    override fun pickerView(pickerView: UIPickerView, accessibilityLabelForComponent: Long): String =
        if (accessibilityLabelForComponent == HOURS_COMPONENT) hoursLabel else minutesLabel

    @OptIn(BetaInteropApi::class)
    @ObjCSignatureOverride
    override fun pickerView(
        pickerView: UIPickerView,
        attributedTitleForRow: Long,
        forComponent: Long,
    ): NSAttributedString {
        val text = attributedTitleForRow.toString().padStart(if (padValues) 2 else 1, '0')
        return NSAttributedString.create(string = text, attributes = mapOf(NSForegroundColorAttributeName to rowColor))
    }

    @ObjCSignatureOverride
    override fun pickerView(pickerView: UIPickerView, didSelectRow: Long, inComponent: Long) {
        val value = didSelectRow.toInt()
        if (inComponent == HOURS_COMPONENT) {
            selectedHour = value
            onHoursChange(value)
        } else if (selectedHour != MAX_WORK_DURATION_HOURS) {
            selectedMinute = value
            onMinutesChange(value)
        }
    }
}
