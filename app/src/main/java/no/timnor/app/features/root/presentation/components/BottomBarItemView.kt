package no.timnor.app.features.root.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import no.timnor.app.shared.ui.theme.timnorDimensions
import no.timnor.app.shared.ui.theme.timnorSpacing

@Composable
fun BottomBarItemView(
    item: BottomBarItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme

    val contentColor = when {
        selected -> colors.primary
        else -> colors.onSurfaceVariant
    }

    Column(
        modifier = modifier
            .heightIn(min = MaterialTheme.timnorDimensions.navigationItemMinHeight)
            .clip(MaterialTheme.shapes.medium)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(
                horizontal = MaterialTheme.timnorSpacing.extraSmall,
                vertical = MaterialTheme.timnorSpacing.extraSmall,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = if (selected) item.activeIcon else item.icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(MaterialTheme.timnorDimensions.standardIcon),
        )

        Spacer(Modifier.height(MaterialTheme.timnorSpacing.extraSmall))

        Text(
            text = item.label,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            textAlign = TextAlign.Center,

            // To linjer gjør løsningen mer robust for større tekst.
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
