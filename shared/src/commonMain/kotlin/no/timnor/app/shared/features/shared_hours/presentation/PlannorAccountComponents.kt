package no.timnor.app.shared.features.shared_hours.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.Role
import no.timnor.app.shared.ui.theme.timnorDimensions
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.arrow_right
import no.timnor.app.shared.generated.resources.done
import no.timnor.app.shared.generated.resources.info
import no.timnor.app.shared.generated.resources.plannor_tab
import no.timnor.app.shared.generated.resources.plannor_account_private_hours
import no.timnor.app.shared.generated.resources.plannor_privacy_hide
import no.timnor.app.shared.generated.resources.plannor_privacy_summary
import no.timnor.app.shared.generated.resources.plannor_profile_connected
import no.timnor.app.shared.generated.resources.plannor_profile_projects_selected
import no.timnor.app.shared.ui.theme.timnorSpacing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Account identity, not a claim about internet connectivity or successful sync. */
@Composable
fun PlannorProfileCard(username: String, selectedCount: Int, modifier: Modifier = Modifier) {
    val spacing = MaterialTheme.timnorSpacing
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.surfaceContainerLow,
        shape = MaterialTheme.shapes.large,
    ) {
        Column(Modifier.padding(spacing.medium), verticalArrangement = Arrangement.spacedBy(spacing.medium)) {
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.medium), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = MaterialTheme.shapes.extraLarge, color = colors.primaryContainer) {
                    Text(username.trim().take(1).uppercase().ifBlank { stringResource(Res.string.plannor_tab).take(1) },
                        modifier = Modifier.padding(spacing.medium), style = MaterialTheme.typography.titleLarge,
                        color = colors.onPrimaryContainer)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)) {
                    Text(username, style = MaterialTheme.typography.titleLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.extraSmall), verticalAlignment = Alignment.CenterVertically) {
                        Icon(painterResource(Res.drawable.done), null, tint = colors.primary, modifier = Modifier.size(MaterialTheme.timnorDimensions.compactIcon))
                        Text(stringResource(Res.string.plannor_profile_connected), color = colors.primary,
                            style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                    }
                }
            }
            Text(stringResource(Res.string.plannor_profile_projects_selected, selectedCount),
                style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
        }
    }
}

/** Avoid a wall of text, retain the full privacy explanation on an accessible disclosure. */
@Composable
fun PlannorPrivacyDisclosure(modifier: Modifier = Modifier) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val spacing = MaterialTheme.timnorSpacing
    val colors = MaterialTheme.colorScheme
    val toggleLabel = stringResource(
        if (expanded) Res.string.plannor_privacy_hide else Res.string.plannor_privacy_summary,
    )
    Surface(modifier = modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium,
        color = colors.surfaceContainerLow) {
        Column {
            Row(
                Modifier.fillMaxWidth().heightIn(min = MaterialTheme.timnorDimensions.minTouchTarget)
                    .clickable(role = Role.Button, onClickLabel = toggleLabel) { expanded = !expanded }
                    .padding(spacing.small),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.small),
            ) {
                Icon(painterResource(Res.drawable.info), null, tint = colors.primary, modifier = Modifier.size(MaterialTheme.timnorDimensions.mediumIcon))
                Text(stringResource(Res.string.plannor_privacy_summary), modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium)
                Icon(painterResource(Res.drawable.arrow_right), null, tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(MaterialTheme.timnorDimensions.mediumIcon).rotate(if (expanded) 90f else 0f))
            }
            if (expanded) {
                Text(stringResource(Res.string.plannor_account_private_hours),
                    modifier = Modifier.padding(start = spacing.medium, end = spacing.medium, bottom = spacing.medium),
                    color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
