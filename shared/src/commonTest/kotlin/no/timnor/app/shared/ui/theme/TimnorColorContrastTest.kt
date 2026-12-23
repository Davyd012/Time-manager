package no.timnor.app.shared.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.test.Test
import kotlin.test.assertTrue

class TimnorColorContrastTest {
    @Test
    fun readableTextAndInteractiveColorsInBothThemes() {
        for (dark in listOf(false, true)) {
            val colors = timnorColorScheme(dark)
            val containers = listOf(
                "selected project/date" to (colors.onPrimaryContainer to colors.primaryContainer),
                "primary action" to (colors.onPrimary to colors.primary),
                "secondary action" to (colors.onSecondary to colors.secondary),
                "tertiary action" to (colors.onTertiary to colors.tertiary),
                "pending sync" to (colors.onSecondaryContainer to colors.secondaryContainer),
                "linked/account required" to (colors.onTertiaryContainer to colors.tertiaryContainer),
                "timeline entry" to (colors.secondaryContainer to colors.onSecondaryContainer),
                "error action" to (colors.onError to colors.error),
                "sync review" to (colors.onErrorContainer to colors.errorContainer),
                "background" to (colors.onBackground to colors.background),
                "stopwatch pause" to (colors.inverseOnSurface to colors.inverseSurface),
            )
            containers.forEach { (label, pair) ->
                assertContrast(pair.first, pair.second, 4.5f, "$dark $label")
            }
            val surfaces = listOf(
                colors.surface, colors.surfaceDim, colors.surfaceBright,
                colors.surfaceContainerLowest, colors.surfaceContainerLow,
                colors.surfaceContainer, colors.surfaceContainerHigh, colors.surfaceContainerHighest,
            )
            surfaces.forEachIndexed { index, background ->
                listOf(colors.onSurface, colors.onSurfaceVariant, colors.primary,
                    colors.secondary, colors.tertiary, colors.error).forEachIndexed { role, foreground ->
                    assertContrast(foreground, background, 4.5f, "$dark surface $index role $role")
                }
                assertContrast(colors.outline, background, 3f, "$dark outline $index")
            }
            assertContrast(colors.onPrimaryContainer, colors.primaryContainer, 3f, "$dark selected date border")
        }
    }

    private fun assertContrast(foreground: Color, background: Color, minimum: Float, label: String) {
        val a = foreground.luminance()
        val b = background.luminance()
        val contrast = (maxOf(a, b) + 0.05f) / (minOf(a, b) + 0.05f)
        assertTrue(contrast >= minimum, "$label: $contrast < $minimum")
    }
}
