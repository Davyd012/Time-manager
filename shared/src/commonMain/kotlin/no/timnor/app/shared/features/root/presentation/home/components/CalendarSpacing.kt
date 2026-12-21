package no.timnor.app.shared.features.root.presentation.home.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.lerp
import no.timnor.app.shared.ui.theme.TimnorSpacing

internal data class CalendarSpacing(
    val margin: Dp,
    val inset: Dp,
    val gap: Dp,
    val rowHeight: Dp,
    val sectionGap: Dp,
)

/** Interpolate the whole grid together so padding never crowds out the seven dates. */
internal fun TimnorSpacing.calendarSpacing(
    width: Dp,
    height: Dp,
    rows: Int,
    fontScale: Float,
): CalendarSpacing {
    val compact = CalendarSpacing(small, extraSmall, extraSmall / 2, extraLarge + medium, small)
    val regular = CalendarSpacing(medium, small + extraSmall, extraSmall, extraLarge * 2, medium)
    val roomy = CalendarSpacing(large, medium, small, extraLarge * 2 + small, large)
    val scale = fontScale.coerceAtLeast(1f)

    // Reserve the toolbar, selector, weekday labels and the in-card monthly overview.
    // Text that needs more room can still grow and scroll beyond this estimate.
    val controls = extraLarge * 2 + compact.rowHeight + extraLarge
    val overview = extraLarge * 4
    fun requiredHeight(layout: CalendarSpacing) =
        controls + overview + layout.sectionGap * 2 + layout.inset * 2 +
            layout.rowHeight * rows + layout.gap * (rows - 1)

    val availableWidth = width / scale
    val availableHeight = height / scale
    val regularWidth = regular.margin * 2 + regular.inset * 2 +
        compact.rowHeight * 7 + regular.gap * 6
    val widthStep = regular.rowHeight + medium
    fun interpolate(start: CalendarSpacing, end: CalendarSpacing, startWidth: Dp): CalendarSpacing {
        val widthFraction = (availableWidth - startWidth) / widthStep
        val heightFraction = (availableHeight - requiredHeight(start)) /
            (requiredHeight(end) - requiredHeight(start))
        val fraction = minOf(widthFraction, heightFraction).coerceIn(0f, 1f)
        return CalendarSpacing(
            margin = lerp(start.margin, end.margin, fraction),
            inset = lerp(start.inset, end.inset, fraction),
            gap = lerp(start.gap, end.gap, fraction),
            rowHeight = lerp(start.rowHeight, end.rowHeight, fraction),
            sectionGap = lerp(start.sectionGap, end.sectionGap, fraction),
        )
    }
    return if (availableWidth >= regularWidth && availableHeight >= requiredHeight(regular)) {
        interpolate(regular, roomy, regularWidth)
    } else {
        interpolate(compact, regular, regularWidth - widthStep)
    }
}
