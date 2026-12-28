package no.timnor.app.shared.features.root.presentation.home.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import kotlinx.datetime.LocalDate
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import kotlinx.coroutines.launch
import kotlin.time.Clock
import no.timnor.app.shared.domain.calendar.interpolateCalendarCoordinate
import no.timnor.app.shared.domain.calendar.monthGridDates
import no.timnor.app.shared.domain.calendar.monthGridDateRow
import no.timnor.app.shared.domain.calendar.monthGridLayout
import no.timnor.app.shared.domain.calendar.monthGridRow
import no.timnor.app.shared.domain.calendar.weekDates
import no.timnor.app.shared.ui.theme.timnorSpacing
import no.timnor.app.shared.platform.motion.rememberSystemAnimationsEnabled

private data class CalendarCellGeometry(
    val date: LocalDate,
    val column: Int,
    val row: Int,
    val inMonth: Boolean,
    val selectedWeekDate: Boolean,
)

/**
 * One date-keyed set of nodes occupies both the week and month endpoints.
 * Selected-week cells move into their real month row; surrounding dates reveal
 * in place as the measured calendar grows.
 */
@Composable
internal fun CalendarMonthGrid(
    month: LocalDate,
    selectedDate: LocalDate,
    selectedGridDate: LocalDate?,
    metrics: CalendarGridMetrics,
    weekdays: List<String>,
    expansionProgress: Float,
    interactive: Boolean,
    onSelectWeekDate: (LocalDate) -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = expansionProgress.coerceIn(0f, 1f)
    val monthStyle = p >= 0.5f
    val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
    val weekOffset = remember { Animatable(0f) }
    val weekWidthPx = remember { androidx.compose.runtime.mutableIntStateOf(0) }
    val coroutineScope = rememberCoroutineScope()
    val animationsEnabled = rememberSystemAnimationsEnabled()
    val swipeThresholdPx = with(LocalDensity.current) { (MaterialTheme.timnorSpacing.extraLarge * 2).toPx() }
    val monthNumber = month.month.ordinal + 1
    val year = month.year
    val gridDates = remember(year, monthNumber) { monthGridDates(year, monthNumber) }
    val selectedWeek = remember(selectedDate) { weekDates(selectedDate).toSet() }
    val dates = remember(gridDates, selectedWeek) {
        (gridDates + selectedWeek).distinct().sorted()
    }
    val rows = remember(year, monthNumber) {
        monthGridLayout(year, monthNumber).let {
            (it.leadingEmptyDays + it.daysInMonth + it.trailingEmptyDays) / 7
        }
    }
    val cells = remember(dates, gridDates, selectedWeek, year, monthNumber, rows) {
        dates.map { date ->
            CalendarCellGeometry(
                date = date,
                column = date.dayOfWeek.ordinal,
                row = monthGridDateRow(date, year, monthNumber) ?: rows + 1,
                inMonth = date.year == year && date.month.ordinal + 1 == monthNumber,
                selectedWeekDate = date in selectedWeek,
            )
        }
    }
    val collapsedCellHeightPx = metrics.weekHeight
    val expandedCellHeightPx = metrics.rowHeight
    val weekdayHeightPx = metrics.headerHeight
    val columnSpacingPx = metrics.gap
    val rowSpacingPx = metrics.gap
    val selectedMonthRow = remember(selectedDate, year, monthNumber, rows) {
        monthGridRow(selectedDate, year, monthNumber) ?: rows + 1
    }

    Layout(
        modifier = modifier.fillMaxWidth().clipToBounds()
            .onSizeChanged { weekWidthPx.intValue = it.width }
            .graphicsLayer { translationX = weekOffset.value }
            .pointerInput(p, selectedDate, swipeThresholdPx, animationsEnabled) {
                if (p < 0.5f) {
                    var horizontalDrag = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { horizontalDrag = 0f },
                        onHorizontalDrag = { change, amount ->
                            horizontalDrag += amount
                            change.consume()
                        },
                        onDragEnd = {
                            val dayOffset = when {
                                horizontalDrag <= -swipeThresholdPx -> 7
                                horizontalDrag >= swipeThresholdPx -> -7
                                else -> 0
                            }
                            if (dayOffset != 0) {
                                coroutineScope.launch {
                                    val width = weekWidthPx.intValue.toFloat()
                                    weekOffset.snapTo(if (dayOffset > 0) width * 0.14f else -width * 0.14f)
                                    onSelectWeekDate(selectedDate.plus(dayOffset, DateTimeUnit.DAY))
                                    if (animationsEnabled) {
                                        weekOffset.animateTo(0f, tween(durationMillis = 180))
                                    } else {
                                        weekOffset.snapTo(0f)
                                    }
                                }
                            }
                            horizontalDrag = 0f
                        },
                        onDragCancel = { horizontalDrag = 0f },
                    )
                }
            }
            .testTag("calendar-morph-grid"),
        content = {
            weekdays.forEachIndexed { index, weekday ->
                key("weekday-$index") {
                    Box(
                        Modifier.testTag("calendar-weekday-label-$index")
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .then(if (p > 0.01f) Modifier else Modifier.clearAndSetSemantics {}),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = weekday.take(metrics.weekdayLength),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                        )
                    }
                }
            }
            cells.forEach { cell ->
                key(cell.date) {
                    val cellClick = remember(cell.date, monthStyle, onSelectWeekDate, onSelectDate) {
                        {
                            if (monthStyle) onSelectDate(cell.date) else onSelectWeekDate(cell.date)
                        }
                    }
                    MorphCalendarDateCell(
                        date = cell.date,
                        weekday = weekdays[cell.column].take(metrics.weekdayLength),
                        weekdayAlpha = if (cell.selectedWeekDate) {
                            (1f - (p / 0.15f).coerceIn(0f, 1f))
                        } else 0f,
                        duration = metrics.durations[cell.date],
                        selected = if (!monthStyle) selectedDate == cell.date
                        else selectedGridDate == cell.date || (selectedGridDate == null && selectedDate == cell.date),
                        inMonth = cell.inMonth,
                        selectedWeekDate = cell.selectedWeekDate,
                        visible = when {
                            cell.selectedWeekDate && cell.row >= rows -> p < 0.999f
                            cell.selectedWeekDate -> true
                            !cell.inMonth -> false
                            else -> p > 0.01f || cell.selectedWeekDate
                        },
                        enabled = if (!monthStyle) cell.selectedWeekDate else interactive && cell.inMonth,
                        monthStyle = monthStyle,
                        onClick = cellClick,
                        isToday = cell.date == today,
                    )
                }
            }
        },
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        val availableWidth = (width - columnSpacingPx * 6).coerceAtLeast(7)
        val cellWidth = availableWidth / 7
        val remainder = availableWidth % 7
        val currentCellHeightPx = interpolateCalendarCoordinate(
            collapsedCellHeightPx.toFloat(),
            expandedCellHeightPx.toFloat(),
            p,
        ).toInt()
        val height = interpolateCalendarCoordinate(
            collapsedCellHeightPx.toFloat(),
            (weekdayHeightPx + rows * expandedCellHeightPx + (rows - 1).coerceAtLeast(0) * rowSpacingPx).toFloat(),
            p,
        ).toInt().coerceIn(constraints.minHeight, constraints.maxHeight)
        val placeables = measurables.drop(7).mapIndexed { index, measurable ->
            val cell = cells[index]
            val col = cell.column
            val cellW = cellWidth + if (col < remainder) 1 else 0
            measurable.measure(Constraints.fixed(cellW, currentCellHeightPx))
        }
        val labels = measurables.take(7).mapIndexed { index, measurable ->
            val labelW = cellWidth + if (index < remainder) 1 else 0
            measurable.measure(Constraints.fixed(labelW, weekdayHeightPx))
        }
        layout(width, height) {
            placeables.forEachIndexed { index, placeable ->
                val cell = cells[index]
                val col = cell.column
                val x = col * cellWidth + minOf(col, remainder) + col * columnSpacingPx
                val targetY = weekdayHeightPx + cell.row * (expandedCellHeightPx + rowSpacingPx)
                val selectedRowOrigin = interpolateCalendarCoordinate(
                    0f,
                    (weekdayHeightPx + selectedMonthRow * (expandedCellHeightPx + rowSpacingPx)).toFloat(),
                    p,
                )
                val y = if (cell.selectedWeekDate) {
                    interpolateCalendarCoordinate(0f, targetY.toFloat(), p).toInt()
                } else {
                    (selectedRowOrigin + (cell.row - selectedMonthRow) * (expandedCellHeightPx + rowSpacingPx)).toInt()
                }
                val shown = when {
                    cell.selectedWeekDate && cell.row >= rows -> 1f - p
                    cell.selectedWeekDate -> 1f
                    !cell.inMonth -> 0f
                    else -> p
                }
                placeable.placeWithLayer(x, y) { alpha = shown }
            }
            labels.forEachIndexed { index, placeable ->
                val x = index * cellWidth + minOf(index, remainder) + index * columnSpacingPx
                placeable.placeWithLayer(x, 0) { alpha = ((p - 0.20f) / 0.10f).coerceIn(0f, 1f) }
            }
        }
    }
}

@Composable
private fun MorphCalendarDateCell(
    date: LocalDate,
    weekday: String,
    weekdayAlpha: Float,
    duration: CalendarDuration?,
    selected: Boolean,
    inMonth: Boolean,
    selectedWeekDate: Boolean,
    visible: Boolean,
    monthStyle: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    isToday: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxSize()
            .testTag(if (inMonth) "calendar-month-day-${date}" else "calendar-date-${date}" )
            .semantics { this.selected = selected }
            .then(if (visible) Modifier else Modifier.clearAndSetSemantics {}),
        shape = MaterialTheme.shapes.medium,
        color = when {
            selected -> colors.primaryContainer
            !monthStyle && selectedWeekDate -> colors.surfaceContainerLow
            !monthStyle -> colors.surface
            else -> if (monthStyle) colors.surfaceContainerHigh else colors.surface
        },
        contentColor = when {
            selected -> colors.onPrimaryContainer
            monthStyle && !inMonth -> colors.onSurfaceVariant
            else -> colors.onSurface
        },
        border = when {
            selected -> BorderStroke(1.dp, colors.onPrimaryContainer)
            isToday -> BorderStroke(1.dp, colors.outline)
            else -> null
        },
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (weekdayAlpha > 0f) {
                    Text(
                        text = weekday,
                        modifier = Modifier.alpha(weekdayAlpha),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                    )
                }
                Text(
                    text = date.day.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    autoSize = TextAutoSize.StepBased(
                        minFontSize = MaterialTheme.typography.labelSmall.fontSize,
                        maxFontSize = MaterialTheme.typography.titleMedium.fontSize,
                    ),
                )
                if (duration != null) {
                    val label = if (monthStyle) duration.display else duration.weekDisplay
                    if (label == null) {
                        Box(
                            Modifier.size(MaterialTheme.timnorSpacing.small)
                                .background(LocalContentColor.current, CircleShape)
                                .semantics { contentDescription = duration.full },
                        )
                    } else {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = TextAlign.Center,
                            softWrap = false,
                        )
                    }
                }
            }
        }
    }
}
