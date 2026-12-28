package no.timnor.app.shared.features.shared_hours.presentation

/** Pixel geometry independent of Compose, so edge cases can be exercised on the JVM. */
internal enum class SpotlightSide { Above, Below, SafeCenter }

internal data class SpotlightPlacement(val y: Int, val maxHeight: Int, val side: SpotlightSide)

internal fun spotlightPlacement(
    safeTop: Int,
    safeBottom: Int,
    anchorTop: Int,
    anchorBottom: Int,
    gap: Int,
    preferredHeight: Int,
    minUsableHeight: Int,
): SpotlightPlacement {
    val total = (safeBottom - safeTop).coerceAtLeast(0)
    val top = anchorTop.coerceIn(safeTop, safeTop + total)
    val bottom = anchorBottom.coerceIn(safeTop, safeTop + total)
    val above = (top - gap - safeTop).coerceIn(0, total)
    val below = (safeBottom - bottom - gap).coerceIn(0, total)
    return when {
        preferredHeight <= above -> SpotlightPlacement(top - gap - preferredHeight, above, SpotlightSide.Above)
        preferredHeight <= below -> SpotlightPlacement(bottom + gap, below, SpotlightSide.Below)
        above >= below && above >= minUsableHeight ->
            SpotlightPlacement(safeTop, above, SpotlightSide.Above)
        below >= minUsableHeight ->
            SpotlightPlacement(bottom + gap, below, SpotlightSide.Below)
        else -> SpotlightPlacement(safeTop, total, SpotlightSide.SafeCenter)
    }
}
