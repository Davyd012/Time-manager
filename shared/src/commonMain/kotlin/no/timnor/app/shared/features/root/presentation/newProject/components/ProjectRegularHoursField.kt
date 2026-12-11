package no.timnor.app.shared.features.root.presentation.newProject.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import no.timnor.app.shared.domain.work.RegularWorkHours
import no.timnor.app.shared.domain.work.WeeklyWorkSchedule
import no.timnor.app.shared.domain.work.defaultRegularWorkHours
import no.timnor.app.shared.features.root.presentation.home.new_work.WorkHoursMinutesPicker
import no.timnor.app.shared.features.root.presentation.home.new_work.fullWeekdayResource
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.arrow_right
import no.timnor.app.shared.generated.resources.calendar
import no.timnor.app.shared.generated.resources.clock_outline
import no.timnor.app.shared.generated.resources.project_regular_duration
import no.timnor.app.shared.generated.resources.project_regular_duration_title
import no.timnor.app.shared.generated.resources.project_regular_hours
import no.timnor.app.shared.generated.resources.project_regular_hours_hide
import no.timnor.app.shared.generated.resources.project_regular_hours_show
import no.timnor.app.shared.generated.resources.project_regular_start_title
import no.timnor.app.shared.generated.resources.stopwatch
import no.timnor.app.shared.ui.theme.timnorSpacing
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ProjectRegularHoursField(
    schedule: WeeklyWorkSchedule,
    onChange: (weekday: Int, hours: RegularWorkHours?) -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val stateHolder = rememberSaveableStateHolder()
    val spacing = MaterialTheme.timnorSpacing
    val action = stringResource(
        if (expanded) Res.string.project_regular_hours_hide else Res.string.project_regular_hours_show,
    )
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .clickable(role = Role.Button, onClickLabel = action) { expanded = !expanded }
                .minimumInteractiveComponentSize()
                .padding(horizontal = spacing.small),
            horizontalArrangement = Arrangement.spacedBy(spacing.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(Res.drawable.calendar), null, tint = MaterialTheme.colorScheme.primary)
            Text(
                stringResource(Res.string.project_regular_hours),
                Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
            )
            Icon(painterResource(Res.drawable.arrow_right), null, Modifier.rotate(if (expanded) 270f else 90f))
        }
        if (expanded) {
            stateHolder.SaveableStateProvider("week") {
                RegularHoursWeek(schedule, onChange)
            }
        }
    }
}

@Composable
private fun RegularHoursWeek(
    schedule: WeeklyWorkSchedule,
    onChange: (Int, RegularWorkHours?) -> Unit,
) {
    val names = (0..6).map { stringResource(fullWeekdayResource(it)) }
    val spacing = MaterialTheme.timnorSpacing
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val style = MaterialTheme.typography.bodyMedium
    fun textWidth(text: String) = with(density) { textMeasurer.measure(text, style = style).size.width.toDp() }

    // Reserve space for both digits in each value and for the longest localized weekday.
    val clockWidth = textWidth("00:00") + spacing.extraLarge
    val durationWidth =
        textWidth(stringResource(Res.string.project_regular_duration, 24, 59)) + spacing.extraLarge
    val weekdayWidth = names.maxOf(::textWidth) + spacing.extraLarge + spacing.small

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val inline = maxWidth >= weekdayWidth + clockWidth + durationWidth
        Column {
            names.forEachIndexed { index, day ->
                val weekday = index + 1
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                RegularDayRow(
                    weekday = weekday,
                    day = day,
                    hours = schedule.days[weekday],
                    inline = inline,
                    clockWidth = clockWidth,
                    durationWidth = durationWidth,
                    onChange = { onChange(weekday, it) },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun RegularDayRow(
    weekday: Int,
    day: String,
    hours: RegularWorkHours?,
    inline: Boolean,
    clockWidth: Dp,
    durationWidth: Dp,
    onChange: (RegularWorkHours?) -> Unit,
) {
    var previousHours by rememberSaveable(
        stateSaver = listSaver<RegularWorkHours?, Int>(
            save = { it?.let { value -> listOf(value.startMinute, value.durationMinutes) }.orEmpty() },
            restore = { RegularWorkHours(it[0], it[1]) },
        ),
    ) { mutableStateOf(null) }
    var editing by rememberSaveable { mutableStateOf<RegularHoursValue?>(null) }
    val shownHours = hours ?: previousHours
    val start = (shownHours ?: defaultRegularWorkHours(weekday)).startTime
    val duration = shownHours?.durationMinutes ?: 0
    val enabled = hours != null
    val startTitle = stringResource(Res.string.project_regular_start_title, day)
    val durationTitle = stringResource(Res.string.project_regular_duration_title, day)
    val spacing = MaterialTheme.timnorSpacing
    val dayToggle: @Composable (Modifier) -> Unit = { modifier ->
        Row(
            modifier = modifier.testTag("project-day-$weekday")
                .toggleable(enabled, role = Role.Checkbox) { checked ->
                    if (!checked) previousHours = hours
                    onChange(if (checked) previousHours ?: defaultRegularWorkHours(weekday) else null)
                }.minimumInteractiveComponentSize().padding(end = spacing.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = enabled, onCheckedChange = null, modifier = Modifier.width(spacing.extraLarge))
            Text(
                day,
                style = MaterialTheme.typography.bodyMedium,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    val controls: @Composable () -> Unit = {
        RegularHoursControl(
            start.toString(), startTitle, Res.drawable.clock_outline, enabled,
            Modifier.width(clockWidth).testTag("project-start-$weekday"),
        ) { editing = RegularHoursValue.Start }
        RegularHoursControl(
            stringResource(Res.string.project_regular_duration, duration / 60, duration % 60),
            durationTitle, Res.drawable.stopwatch, enabled,
            Modifier.width(durationWidth).testTag("project-duration-$weekday"),
        ) { editing = RegularHoursValue.Duration }
    }
    if (inline) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            dayToggle(Modifier.weight(1f))
            controls()
        }
    } else {
        Column(Modifier.fillMaxWidth()) {
            dayToggle(Modifier.fillMaxWidth())
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) { controls() }
        }
    }

    val value = editing
    if (hours != null && value != null) {
        val isStart = value == RegularHoursValue.Start
        val minutes = if (isStart) hours.startMinute else hours.durationMinutes
        ModalBottomSheet(
            onDismissRequest = { editing = null },
            sheetState = rememberBottomSheetState(
                initialValue = SheetValue.Hidden,
                enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
            ),
            sheetGesturesEnabled = false,
            dragHandle = null,
        ) {
            WorkHoursMinutesPicker(
                initialHours = minutes / 60,
                initialMinutes = minutes % 60,
                title = if (isStart) startTitle else durationTitle,
                onDismiss = { editing = null },
                onConfirm = { hour, minute ->
                    val selected = hour * 60 + minute
                    onChange(if (isStart) hours.copy(startMinute = selected) else hours.copy(durationMinutes = selected))
                    editing = null
                },
                isStartTime = isStart,
            )
        }
    }
}

@Composable
private fun RegularHoursControl(
    value: String,
    action: String,
    icon: DrawableResource,
    enabled: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val spacing = MaterialTheme.timnorSpacing
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier.clickable(enabled = enabled, role = Role.Button, onClickLabel = action, onClick = onClick)
            .minimumInteractiveComponentSize()
            .padding(horizontal = spacing.extraSmall),
        horizontalArrangement = Arrangement.spacedBy(spacing.extraSmall),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painterResource(icon),
            contentDescription = action,
            modifier = Modifier.size(spacing.medium),
            tint = if (enabled) colors.primary else colors.onSurfaceVariant,
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            color = if (enabled) colors.onSurface else colors.onSurfaceVariant,
        )
    }
}

private enum class RegularHoursValue { Start, Duration }
