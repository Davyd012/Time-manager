package no.timnor.app.features.root.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import no.timnor.app.shared.ui.theme.timnorDimensions
import no.timnor.app.shared.ui.theme.timnorSpacing
import no.timnor.app.R
import no.timnor.app.navigation.AppRoute
import no.timnor.app.navigation.TopLevelRoute
import no.timnor.app.ui.theme.homeIcon
import no.timnor.app.ui.theme.watchIcon

@Composable
fun BottomBar(
    items: List<BottomBarItem>,
    isCurrent: (TopLevelRoute) -> Boolean,
    onSelect: (TopLevelRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = modifier.fillMaxWidth().testTag("app-bottom-navigation"),
        color = colors.surface,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()

                // Holder innholdet over gesture-hintet/systemnavigasjonen.
                // Surface-bakgrunnen dekker fortsatt området bak systembaren.
                .navigationBarsPadding()

                // Minimum, ikke fast høyde.
                .heightIn(min = MaterialTheme.timnorDimensions.navigationBarMinHeight)

                // Luft rundt selve navigasjonsinnholdet.
                .padding(
                    horizontal = MaterialTheme.timnorSpacing.small,
                    vertical = MaterialTheme.timnorSpacing.extraSmall,
                ),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { item ->
                BottomBarItemView(
                    item = item,
                    selected = isCurrent(item.direction),
                    onClick = {
                        onSelect(item.direction)
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
