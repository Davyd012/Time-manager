package no.timnor.app.shared.features.root.presentation.home.new_work

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import kotlinx.datetime.LocalDate
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.delete
import no.timnor.app.shared.generated.resources.done
import no.timnor.app.shared.generated.resources.work_period_submit
import no.timnor.app.shared.generated.resources.work_period_no_regular_days
import no.timnor.app.shared.generated.resources.work_save_changes
import no.timnor.app.shared.generated.resources.work_save_entry
import no.timnor.app.shared.generated.resources.remove_work
import no.timnor.app.shared.ui.theme.timnorSpacing
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun WorkEntryActions(
    isEditing: Boolean,
    periodRegistration: Boolean,
    periodDates: List<LocalDate>,
    hasSelectedProject: Boolean,
    hasScheduledDays: Boolean,
    canSave: Boolean,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onSubmitPeriod: (List<LocalDate>) -> Unit,
) {
    val spacing = MaterialTheme.timnorSpacing
    Column(
        modifier = Modifier.fillMaxWidth().testTag("work-entry-actions"),
        verticalArrangement = Arrangement.spacedBy(spacing.small),
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        if (periodRegistration) {
            if (hasSelectedProject && periodDates.isNotEmpty() && !hasScheduledDays) {
                Text(
                    stringResource(Res.string.work_period_no_regular_days),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            SaveWorkButton(Res.string.work_period_submit, hasScheduledDays,
                { onSubmitPeriod(periodDates) }, Modifier.fillMaxWidth())
        } else if (isEditing) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val stacked = maxWidth / LocalDensity.current.fontScale.coerceAtLeast(1f) < spacing.extraLarge * 8
                if (stacked) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                        SaveWorkButton(Res.string.work_save_changes, canSave, onSave, Modifier.fillMaxWidth())
                        DeleteWorkButton(onDelete, iconOnly = false, modifier = Modifier.fillMaxWidth())
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.small),
                    ) {
                        DeleteWorkButton(onDelete, iconOnly = true)
                        SaveWorkButton(Res.string.work_save_changes, canSave, onSave, Modifier.weight(1f))
                    }
                }
            }
        } else {
            SaveWorkButton(Res.string.work_save_entry, canSave, onSave, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun SaveWorkButton(label: StringResource, enabled: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val spacing = MaterialTheme.timnorSpacing
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = spacing.large * 2 + spacing.small).testTag("save-work"),
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(horizontal = spacing.medium, vertical = spacing.small),
    ) {
        Icon(painterResource(Res.drawable.done), contentDescription = null)
        Spacer(Modifier.width(spacing.small))
        Text(stringResource(label))
    }
}

@Composable
private fun DeleteWorkButton(onClick: () -> Unit, iconOnly: Boolean, modifier: Modifier = Modifier) {
    val spacing = MaterialTheme.timnorSpacing
    val colors = MaterialTheme.colorScheme
    val minSize = spacing.large * 2 + spacing.small
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.then(if (iconOnly) Modifier.size(minSize) else Modifier.heightIn(min = minSize))
            .testTag("delete-work"),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(spacing.extraSmall / 4, colors.outlineVariant),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.error),
        contentPadding = if (iconOnly) PaddingValues(spacing.extraSmall)
            else PaddingValues(horizontal = spacing.medium, vertical = spacing.small),
    ) {
        Icon(painterResource(Res.drawable.delete),
            contentDescription = if (iconOnly) stringResource(Res.string.remove_work) else null)
        if (!iconOnly) {
            Spacer(Modifier.width(spacing.small))
            Text(stringResource(Res.string.delete))
        }
    }
}
