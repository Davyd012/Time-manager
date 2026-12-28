package no.timnor.app.shared.features.shared_hours.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Constraints
import no.timnor.app.shared.ui.theme.timnorDimensions
import no.timnor.app.shared.ui.theme.timnorSpacing
import kotlin.math.roundToInt

@Composable
internal fun SpotlightOverlay(
    kind: PlannorHint,
    anchor: Rect?,
    safe: WindowInsets,
    onDismiss: () -> Unit,
) {
    val title = kind.title()
    val body = kind.body()
    val colors = MaterialTheme.colorScheme
    val spacing = MaterialTheme.timnorSpacing
    val dimensions = MaterialTheme.timnorDimensions
    val targetShape = MaterialTheme.shapes.medium
    SubcomposeLayout(Modifier.fillMaxSize().testTag("plannor-spotlight")) { constraints ->
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val horizontal = spacing.medium.roundToPx()
        val gap = spacing.medium.roundToPx()
        val safeTop = (safe.getTop(this) + spacing.small.roundToPx()).coerceAtMost(height)
        val safeBottom = (height - safe.getBottom(this) - spacing.small.roundToPx()).coerceAtLeast(safeTop)
        val safeLeft = (safe.getLeft(this, layoutDirection) + horizontal).coerceIn(0, width)
        val safeRight = (width - safe.getRight(this, layoutDirection) - horizontal).coerceIn(safeLeft, width)
        val availableWidth = safeRight - safeLeft
        val cardWidth = minOf(availableWidth, dimensions.coachmarkMaxWidth.roundToPx())
        val availableHeight = safeBottom - safeTop
        val padded = anchor?.let {
            val p = spacing.extraSmall.toPx()
            Rect((it.left - p).coerceAtLeast(0f), (it.top - p).coerceAtLeast(0f),
                (it.right + p).coerceAtMost(width.toFloat()), (it.bottom + p).coerceAtMost(height.toFloat()))
        }
        // Measure once at safe full height to find actual content height (including Dynamic Type).
        val cardConstraints = Constraints(minWidth = cardWidth, maxWidth = cardWidth, maxHeight = availableHeight)
        val natural = subcompose("natural") {
            SpotlightCard(kind, title, body, onDismiss)
        }.single().measure(cardConstraints)
        val placement = if (padded == null) SpotlightPlacement(safeTop, availableHeight, SpotlightSide.SafeCenter)
        else spotlightPlacement(safeTop, safeBottom, padded.top.roundToInt(), padded.bottom.roundToInt(),
            gap, natural.height, dimensions.coachmarkMinSideHeight.roundToPx())
        // In a tight landscape or oversized-font viewport, constrain a scrollable card or center it
        // within the safe rectangle instead of placing it under the status/navigation bar.
        val card = if (natural.height <= placement.maxHeight) natural else {
            subcompose("bounded") { SpotlightCard(kind, title, body, onDismiss) }.single()
                .measure(cardConstraints.copy(maxHeight = placement.maxHeight))
        }
        val x = safeLeft + (availableWidth - card.width) / 2
        val y = when (placement.side) {
            SpotlightSide.Above -> (padded!!.top.roundToInt().coerceIn(safeTop, safeBottom) - gap - card.height)
                .coerceIn(safeTop, safeBottom - card.height)
            SpotlightSide.Below -> placement.y.coerceIn(safeTop, safeBottom - card.height)
            SpotlightSide.SafeCenter -> safeTop + (availableHeight - card.height) / 2
        }
        val scrim = subcompose("scrim") {
            Canvas(Modifier.fillMaxSize().pointerInput(onDismiss) { detectTapGestures { onDismiss() } }) {
                val highlight = padded?.let { target ->
                    val outline = targetShape.createOutline(target.size, layoutDirection, this)
                    val localPath = Path().apply {
                        when (outline) {
                            is Outline.Rectangle -> addRect(outline.rect)
                            is Outline.Rounded -> addRoundRect(outline.roundRect)
                            is Outline.Generic -> addPath(outline.path)
                        }
                    }
                    Path().apply { addPath(localPath, target.topLeft) }
                }
                val scrimPath = Path().apply {
                    fillType = PathFillType.EvenOdd
                    addRect(Rect(0f, 0f, size.width, size.height))
                    highlight?.let { addPath(it) }
                }
                drawPath(scrimPath, colors.scrim.copy(alpha = dimensions.coachmarkScrimOpacity))
                highlight?.let { drawPath(it, colors.outline, style = Stroke(dimensions.coachmarkOutlineWidth.toPx())) }
                if (padded != null && placement.side != SpotlightSide.SafeCenter) {
                    val halfWidth = minOf(dimensions.coachmarkArrowHalfWidth.toPx(), card.width / 2f)
                    val edge = if (placement.side == SpotlightSide.Above) y + card.height.toFloat() else y.toFloat()
                    val direction = if (placement.side == SpotlightSide.Above) 1 else -1
                    val inset = minOf(spacing.large.toPx(), card.width / 2f)
                    val center = padded.center.x.coerceIn(x + inset, x + card.width - inset)
                    val arrow = Path().apply {
                        moveTo(center - halfWidth, edge)
                        lineTo(center, edge + direction * spacing.small.toPx())
                        lineTo(center + halfWidth, edge)
                        close()
                    }
                    drawPath(arrow, colors.surfaceContainerHigh)
                }
            }
        }.single().measure(Constraints.fixed(width, height))
        layout(width, height) {
            scrim.place(0, 0)
            card.place(x, y)
        }
    }
}
