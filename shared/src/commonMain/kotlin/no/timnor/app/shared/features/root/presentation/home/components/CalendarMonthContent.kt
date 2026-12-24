package no.timnor.app.shared.features.root.presentation.home.components

import no.timnor.app.shared.domain.calendar.calendarVisibleWorks
import no.timnor.app.shared.domain.calendar.worksInCalendarMonth
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.ui.unit.lerp
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import no.timnor.app.shared.data.persistence.StoredProject
import no.timnor.app.shared.data.persistence.StoredWork
import no.timnor.app.shared.domain.project.calendarMonthPay
import no.timnor.app.shared.domain.time.utcLocalDateTimeFromEpochSeconds
import no.timnor.app.shared.features.calendar.presentation.components.MonthShareSummaryKind
import no.timnor.app.shared.features.calendar.presentation.components.formatMonthShareHours
import no.timnor.app.shared.features.calendar.presentation.components.monthShareSummaryKind
import no.timnor.app.shared.platform.locale.dateMonthName
import no.timnor.app.shared.generated.resources.calendar_day_duration
import no.timnor.app.shared.generated.resources.pay_decimal_separator
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.arrow_back
import no.timnor.app.shared.generated.resources.arrow_right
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
import no.timnor.app.shared.generated.resources.calendar_next_month
import no.timnor.app.shared.generated.resources.calendar_previous_month
import no.timnor.app.shared.generated.resources.share_chooser_title
import no.timnor.app.shared.generated.resources.summary_no_hours
import no.timnor.app.shared.generated.resources.summary_quiet_month
import no.timnor.app.shared.generated.resources.summary_normal_month
import no.timnor.app.shared.generated.resources.summary_active_month
import no.timnor.app.shared.generated.resources.hour_singular
import no.timnor.app.shared.generated.resources.hour_plural
import no.timnor.app.shared.ui.theme.timnorSpacing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CalendarMonthContent(
    calendarSpacing: CalendarSpacing,
    month: LocalDate,
    currentMonth: LocalDate,
    selectedDate: LocalDate?,
    homeSelectedDate: LocalDate,
    works: List<StoredWork>,
    projects: List<StoredProject>,
    selectedProjectIds: Set<Int>?,
    interactive: Boolean,
    weekdays: List<String>,
    expansionProgress: Float,
    scrollState: ScrollState,
    onMonthChange: (LocalDate) -> Unit,
    onSelectWeekDate: (LocalDate) -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onOpenMonthView: (LocalDate) -> Unit,
    onShareMonth: ((String, String) -> Unit)?,
) {
    val monthNumber = month.month.ordinal + 1
    val progress = expansionProgress.coerceIn(0f, 1f)
    val spacing = MaterialTheme.timnorSpacing
    val visibleMonthWorks = remember(works, projects, selectedProjectIds, month) {
        worksInCalendarMonth(calendarVisibleWorks(works, projects, selectedProjectIds), month)
    }
    val byDate = remember(works, projects, selectedProjectIds) {
        calendarVisibleWorks(works, projects, selectedProjectIds)
            .groupBy { utcLocalDateTimeFromEpochSeconds(it.dateEpochSeconds).date }
            .mapValues { (_, entries) -> entries.sumOf(StoredWork::time) }
    }
    val monthSeconds = remember(visibleMonthWorks) { visibleMonthWorks.sumOf { it.time.toLong() } }
    val monthPay = remember(visibleMonthWorks, projects) {
        calendarMonthPay(visibleMonthWorks, projects.associateBy(StoredProject::id))
    }
    val hasConfiguredPay = projects.any { project ->
        (selectedProjectIds == null || project.id in selectedProjectIds) &&
            (project.hourlyRateOre != null || project.weekendHourlyRateOre != null)
    }
    val monthLabel = "${monthName(month.month)} ${month.year}"
    val decimalSeparator = stringResource(Res.string.pay_decimal_separator).single()
    val monthSummary = when (monthShareSummaryKind(monthSeconds)) {
        MonthShareSummaryKind.NoHours -> stringResource(Res.string.summary_no_hours, monthLabel)
        MonthShareSummaryKind.Quiet -> stringResource(
            Res.string.summary_quiet_month,
            monthLabel,
            formatMonthShareHours(monthSeconds, decimalSeparator),
            stringResource(if (monthSeconds == 3600L) Res.string.hour_singular else Res.string.hour_plural),
        )
        MonthShareSummaryKind.Normal -> stringResource(
            Res.string.summary_normal_month,
            formatMonthShareHours(monthSeconds, decimalSeparator),
            stringResource(if (monthSeconds == 3600L) Res.string.hour_singular else Res.string.hour_plural),
            monthLabel,
        )
        MonthShareSummaryKind.Active -> stringResource(
            Res.string.summary_active_month,
            formatMonthShareHours(monthSeconds, decimalSeparator),
            stringResource(if (monthSeconds == 3600L) Res.string.hour_singular else Res.string.hour_plural),
            monthLabel,
        )
    }
    val shareSubject = stringResource(Res.string.share_chooser_title)
    val previousMonthLabel = stringResource(Res.string.calendar_previous_month)
    val nextMonthLabel = stringResource(Res.string.calendar_next_month)
    val swipeThreshold = with(LocalDensity.current) { (MaterialTheme.timnorSpacing.extraLarge * 2).toPx() }
    fun requestMonthChange(target: LocalDate) {
        if (interactive && target != currentMonth) {
            onMonthChange(target)
        }
    }

    Column(
        modifier = Modifier.testTag("calendar-month-content").pointerInput(currentMonth, interactive, swipeThreshold) {
            if (interactive) {
                var horizontalDrag = 0f
                detectHorizontalDragGestures(
                    onDragStart = { horizontalDrag = 0f },
                    onHorizontalDrag = { change, amount ->
                        horizontalDrag += amount
                        change.consume()
                    },
                    onDragEnd = {
                        if (horizontalDrag <= -swipeThreshold) {
                            requestMonthChange(currentMonth.plus(1, DateTimeUnit.MONTH))
                        } else if (horizontalDrag >= swipeThreshold) {
                            requestMonthChange(currentMonth.minus(1, DateTimeUnit.MONTH))
                        }
                        horizontalDrag = 0f
                    },
                    onDragCancel = { horizontalDrag = 0f },
                )
            }
        },
        verticalArrangement = Arrangement.spacedBy(calendarSpacing.sectionGap * progress),
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
                .testTag("calendar-month-selector")
                .layout { measurable, constraints ->
                    val selector = measurable.measure(constraints)
                    layout(selector.width, (selector.height * progress).roundToInt()) {
                        selector.placeRelative(0, 0)
                    }
                }
                .clipToBounds()
                .alpha(progress),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(calendarSpacing.sectionGap, Alignment.CenterHorizontally),
            ) {
                OutlinedIconButton(
                    onClick = { requestMonthChange(currentMonth.minus(1, DateTimeUnit.MONTH)) },
                    modifier = Modifier.semantics { contentDescription = previousMonthLabel },
                    enabled = interactive,
                    colors = IconButtonDefaults.outlinedIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                ) {
                    Icon(painterResource(Res.drawable.arrow_back), contentDescription = null)
                }
                Surface(
                    onClick = { onOpenMonthView(LocalDate(month.year, month.month, 1)) },
                    modifier = Modifier.weight(1f, fill = false),
                    enabled = interactive,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = MaterialTheme.shapes.extraLarge,
                ) {
                    AnimatedContent(
                        targetState = month,
                        modifier = Modifier.heightIn(min = spacing.extraLarge + spacing.medium)
                            .wrapContentSize(Alignment.Center)
                            .padding(horizontal = calendarSpacing.sectionGap, vertical = spacing.extraSmall),
                        contentAlignment = Alignment.Center,
                        transitionSpec = {
                            monthTransitionSpec(forward = targetState > initialState)
                        },
                        label = "calendar-month-title-transition",
                    ) { titleMonth ->
                        Text(
                            text = "${monthName(titleMonth.month).replaceFirstChar { it.titlecase() }} ${titleMonth.year}",
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            autoSize = TextAutoSize.StepBased(
                                minFontSize = MaterialTheme.typography.labelSmall.fontSize,
                                maxFontSize = MaterialTheme.typography.titleMedium.fontSize,
                            ),
                        )
                    }
                }
                OutlinedIconButton(
                    onClick = { requestMonthChange(currentMonth.plus(1, DateTimeUnit.MONTH)) },
                    modifier = Modifier.semantics { contentDescription = nextMonthLabel },
                    enabled = interactive,
                    colors = IconButtonDefaults.outlinedIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                ) {
                    Icon(painterResource(Res.drawable.arrow_right), contentDescription = null)
                }
            }
        }
        Surface(
            modifier = Modifier.fillMaxWidth().testTag("calendar-scroll-content").then(
                if (progress > 0f) Modifier.verticalScroll(scrollState) else Modifier,
            ),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(modifier = Modifier.padding(lerp(spacing.extraSmall, calendarSpacing.inset, progress))) {
                BoxWithConstraints(Modifier.fillMaxWidth().testTag("home-week-strip")) {
                    val metrics = calendarGridMetrics(
                        width = constraints.maxWidth,
                        month = month,
                        selectedDate = homeSelectedDate,
                        secondsByDate = byDate,
                        weekdays = weekdays,
                        calendarSpacing = calendarSpacing,
                        progress = progress,
                    )
                    Column {
                        CalendarMonthGrid(
                            month = month,
                            selectedDate = homeSelectedDate,
                            selectedGridDate = selectedDate,
                            metrics = metrics,
                            weekdays = weekdays,
                            expansionProgress = progress,
                            interactive = interactive,
                            onSelectWeekDate = onSelectWeekDate,
                            onSelectDate = onSelectDate,
                        )
                        val day = selectedDate ?: homeSelectedDate
                        val duration = metrics.durations[day]
                        if (progress >= 0.999f && duration != null && duration.display == null &&
                            day.month == month.month && day.year == month.year
                        ) {
                            Text(
                                text = stringResource(Res.string.calendar_day_duration, day.day, dateMonthName(day.month), duration.full),
                                modifier = Modifier.testTag("calendar-selected-duration").padding(spacing.small),
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }
                }
                if (progress > 0f) {
                    CalendarMonthSummary(
                        totalSeconds = monthSeconds,
                        pay = monthPay,
                        hasConfiguredPay = hasConfiguredPay,
                        interactive = interactive,
                        onShare = onShareMonth?.let { share -> { share(shareSubject, monthSummary) } },
                        modifier = if (progress >= 0.999f) Modifier else Modifier.layout { measurable, constraints ->
                            val summary = measurable.measure(constraints)
                            layout(summary.width, (summary.height * progress).roundToInt()) {}
                        },
                    )
                }
            }
        }
    }
}

@Composable
internal fun monthName(month: Month): String = stringResource(
    when (month) {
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
    },
)

private fun monthTransitionSpec(forward: Boolean): ContentTransform {
    val direction = if (forward) 1 else -1
    return slideInHorizontally(
        animationSpec = tween(durationMillis = 300),
        initialOffsetX = { width -> direction * width / 4 },
    ).plus(fadeIn(animationSpec = tween(durationMillis = 220))) togetherWith
        slideOutHorizontally(
            animationSpec = tween(durationMillis = 300),
            targetOffsetX = { width -> -direction * width / 4 },
        ).plus(fadeOut(animationSpec = tween(durationMillis = 220)))
}
