package no.timnor.app.shared.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import no.timnor.app.shared.ui.theme.timnorDimensions
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.clock_outline
import no.timnor.app.shared.generated.resources.home_outline
import no.timnor.app.shared.generated.resources.home_tab
import no.timnor.app.shared.generated.resources.account_tab
import no.timnor.app.shared.generated.resources.projects_title
import no.timnor.app.shared.generated.resources.work
import no.timnor.app.shared.generated.resources.stopwatch_tab_short
import no.timnor.app.shared.generated.resources.account_outline
import no.timnor.app.shared.ui.theme.timnorSpacing
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Shared tab bar matching the Android reference geometry and content treatment. */
@Composable
fun SharedNavigationBar(
    selectedTab: SharedAppTab,
    onSelectTab: (SharedAppTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val items = listOf(
        NavigationItem(SharedAppTab.Home, stringResource(Res.string.home_tab), Res.drawable.home_outline),
        NavigationItem(SharedAppTab.Projects, stringResource(Res.string.projects_title), Res.drawable.work),
        NavigationItem(SharedAppTab.Stopwatch, stringResource(Res.string.stopwatch_tab_short), Res.drawable.clock_outline),
        NavigationItem(SharedAppTab.Plannor, stringResource(Res.string.account_tab), Res.drawable.account_outline),
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .heightIn(min = MaterialTheme.timnorDimensions.navigationBarMinHeight)
                .padding(
                    horizontal = MaterialTheme.timnorSpacing.small,
                    vertical = MaterialTheme.timnorSpacing.extraSmall,
                ),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { item ->
                val selected = selectedTab == item.destination
                NavigationBarItem(
                    item = item,
                    selected = selected,
                    onClick = { onSelectTab(item.destination) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun NavigationBarItem(
    item: NavigationItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val spacing = MaterialTheme.timnorSpacing
    val contentColor = when {
        selected -> colors.primary
        else -> colors.onSurfaceVariant
    }

    Column(
        modifier = modifier
            .heightIn(min = MaterialTheme.timnorDimensions.navigationItemMinHeight)
            .clip(MaterialTheme.shapes.medium)
            .selectable(
                selected = selected,
                role = Role.Tab,
                onClick = onClick,
            )
            .semantics(mergeDescendants = true) { }
            .padding(horizontal = spacing.extraSmall, vertical = spacing.extraSmall),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            painter = painterResource(item.icon),
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(MaterialTheme.timnorDimensions.standardIcon),
        )
        Spacer(Modifier.height(spacing.extraSmall))
        Text(
            text = item.label,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private data class NavigationItem(
    val destination: SharedAppTab,
    val label: String,
    val icon: DrawableResource,
)
