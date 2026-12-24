package no.timnor.app.shared.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Shared component and adaptive-layout tokens. Spacing remains in TimnorSpacing. */
@Immutable
data class TimnorDimensions(
    val compactIcon: Dp = 16.dp,
    val mediumIcon: Dp = 20.dp,
    val standardIcon: Dp = 24.dp,
    val minTouchTarget: Dp = 48.dp,
    val navigationItemMinHeight: Dp = 56.dp,
    val navigationBarMinHeight: Dp = 72.dp,
    val formMaxWidth: Dp = 560.dp,
    val coachmarkMaxWidth: Dp = 416.dp,
    val coachmarkMinSideHeight: Dp = 208.dp,
    val coachmarkArrowHalfWidth: Dp = 8.dp,
    val coachmarkOutlineWidth: Dp = 2.dp,
    val progressStrokeWidth: Dp = 2.dp,
    val projectPickerMaxHeight: Dp = 384.dp,
    val coachmarkScrimOpacity: Float = 0.57f,
)

internal val LocalTimnorDimensions = staticCompositionLocalOf { TimnorDimensions() }

val MaterialTheme.timnorDimensions: TimnorDimensions
    @Composable
    get() = LocalTimnorDimensions.current
