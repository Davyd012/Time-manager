package no.timnor.app.shared.features.root.presentation.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import kotlinx.datetime.LocalDate
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.arrow_back
import no.timnor.app.shared.generated.resources.calendar
import no.timnor.app.shared.generated.resources.calendar_title
import no.timnor.app.shared.generated.resources.calendar_scroll_mode_disable
import no.timnor.app.shared.generated.resources.calendar_scroll_mode_enable
import no.timnor.app.shared.generated.resources.filter_list
import no.timnor.app.shared.generated.resources.swap_vert
import no.timnor.app.shared.ui.theme.timnorSpacing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CalendarExpandedToolbar(
    month: LocalDate,
    expandedContentEnabled: Boolean,
    expansionProgress: Float,
    visibilityProgress: Float = expansionProgress,
    filterActive: Boolean,
    closeLabel: String,
    monthViewLabel: String,
    filterLabel: String,
    scrollMode: Boolean,
    onToggleScrollMode: () -> Unit,
    onToggleExpanded: (() -> Unit)?,
    onMonthView: (LocalDate) -> Unit,
    onShowFilter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollModeLabel = stringResource(
        if (scrollMode) Res.string.calendar_scroll_mode_disable else Res.string.calendar_scroll_mode_enable,
    )
    val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    Row(
        modifier = modifier.fillMaxWidth()
            .height(MaterialTheme.timnorSpacing.extraLarge * 2 * fontScale * expansionProgress.coerceIn(0f, 1f))
            .clipToBounds()
            .testTag("calendar-expanded-toolbar")
            .alpha(visibilityProgress.coerceIn(0f, 1f))
            .then(if (expandedContentEnabled) Modifier else Modifier.clearAndSetSemantics {}),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        onToggleExpanded?.let { close ->
            IconButton(
                onClick = close,
                enabled = expandedContentEnabled,
                modifier = Modifier
                    .testTag("calendar-close")
                    .semantics { contentDescription = closeLabel },
            ) {
                Icon(painterResource(Res.drawable.arrow_back), contentDescription = null)
            }
        }
        Text(
            stringResource(Res.string.calendar_title),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(
                minFontSize = MaterialTheme.typography.labelSmall.fontSize,
                maxFontSize = MaterialTheme.typography.titleLarge.fontSize,
            ),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.extraSmall),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onToggleScrollMode,
                enabled = expandedContentEnabled,
                modifier = Modifier.testTag("calendar-scroll-mode")
                    .semantics { contentDescription = scrollModeLabel },
            ) {
                Icon(painterResource(Res.drawable.swap_vert), contentDescription = null)
            }
            FilledTonalIconButton(
                onClick = onShowFilter,
                enabled = expandedContentEnabled,
                modifier = Modifier.testTag("calendar-filter").semantics { contentDescription = filterLabel },
                shape = MaterialTheme.shapes.medium,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = if (filterActive) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = if (filterActive) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurface,
                ),
            ) {
                Icon(painterResource(Res.drawable.filter_list), contentDescription = null)
            }
            FilledTonalIconButton(
                onClick = { onMonthView(LocalDate(month.year, month.month, 1)) },
                enabled = expandedContentEnabled,
                modifier = Modifier.semantics { contentDescription = monthViewLabel },
                shape = MaterialTheme.shapes.medium,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
            ) {
                Icon(painterResource(Res.drawable.calendar), contentDescription = null)
            }
        }
    }
}
