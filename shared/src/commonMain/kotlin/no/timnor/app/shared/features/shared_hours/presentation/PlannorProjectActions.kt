package no.timnor.app.shared.features.shared_hours.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.done
import no.timnor.app.shared.generated.resources.edit
import no.timnor.app.shared.generated.resources.icon_add
import no.timnor.app.shared.generated.resources.plannor_link_24
import no.timnor.app.shared.generated.resources.plannor_profile_linked_project
import no.timnor.app.shared.generated.resources.plannor_profile_link_project
import no.timnor.app.shared.generated.resources.plannor_project_add_short
import no.timnor.app.shared.generated.resources.plannor_project_linked_short
import no.timnor.app.shared.generated.resources.plannor_project_add_accessibility
import no.timnor.app.shared.generated.resources.plannor_project_link_accessibility
import no.timnor.app.shared.generated.resources.plannor_project_edit_accessibility
import no.timnor.app.shared.ui.theme.timnorSpacing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Visual-only project actions. Selection and persistence remain in each platform's owner.
 * A linked badge means a local project is linked, never that hours have synced.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlannorProjectActions(
    projectName: String,
    linkedName: String?,
    isLinked: Boolean,
    showAdd: Boolean,
    enabled: Boolean,
    onAdd: () -> Unit,
    onOpenLink: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.timnorSpacing
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.small
    if (isLinked) {
        val dark = colors.surface.luminance() < 0.5f
        val badgeColor = lerp(colors.surfaceContainerLow, colors.tertiaryContainer, if (dark) 0.15f else 0.65f)
        val badgeContent = if (dark) colors.tertiaryContainer else colors.onTertiaryContainer
        Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing.small),
            verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.weight(1f).testTag("plannor-project-linked"),
                shape = shape, color = badgeColor, contentColor = badgeContent) {
                Row(Modifier.padding(horizontal = spacing.small, vertical = spacing.small),
                    horizontalArrangement = Arrangement.spacedBy(spacing.small), verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(Res.drawable.done), contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(if (linkedName.isNullOrBlank()) stringResource(Res.string.plannor_project_linked_short)
                        else stringResource(Res.string.plannor_profile_linked_project, linkedName),
                        modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelMedium)
                }
            }
            Surface(shape = shape, color = colors.surfaceContainerHigh) {
                IconButton(onClick = onOpenLink, enabled = enabled, modifier = Modifier.testTag("plannor-project-edit")) {
                    Icon(painterResource(Res.drawable.edit),
                        contentDescription = stringResource(Res.string.plannor_project_edit_accessibility, projectName),
                        tint = if (enabled) colors.primary else colors.onSurfaceVariant)
                }
            }
        }
    } else {
        FlowRow(modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.small),
            verticalArrangement = Arrangement.spacedBy(spacing.small)) {
            if (showAdd) {
                val addDescription = stringResource(Res.string.plannor_project_add_accessibility, projectName)
                Button(onClick = onAdd, enabled = enabled, shape = shape,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("plannor-project-add")
                        .semantics { contentDescription = addDescription },
                    contentPadding = PaddingValues(horizontal = spacing.medium, vertical = spacing.small)) {
                    Icon(painterResource(Res.drawable.icon_add), null, modifier = Modifier.size(20.dp))
                    Text(stringResource(Res.string.plannor_project_add_short),
                        modifier = Modifier.padding(start = spacing.small).weight(1f, fill = false))
                }
            }
            val linkDescription = stringResource(Res.string.plannor_project_link_accessibility, projectName)
            OutlinedButton(onClick = onOpenLink, enabled = enabled, shape = shape,
                modifier = Modifier.heightIn(min = 48.dp).testTag("plannor-project-link")
                    .semantics { contentDescription = linkDescription },
                contentPadding = PaddingValues(horizontal = spacing.medium, vertical = spacing.small)) {
                Icon(painterResource(Res.drawable.plannor_link_24), null, modifier = Modifier.size(20.dp))
                Text(stringResource(Res.string.plannor_profile_link_project),
                    modifier = Modifier.padding(start = spacing.small).weight(1f, fill = false))
            }
        }
    }
}
