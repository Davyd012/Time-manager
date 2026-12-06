package no.timnor.app.shared.features.root.presentation.home.new_work

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import kotlinx.datetime.LocalDate
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.delete
import no.timnor.app.shared.generated.resources.done
import no.timnor.app.shared.generated.resources.work_period_submit
import no.timnor.app.shared.generated.resources.work_period_no_regular_days
import no.timnor.app.shared.generated.resources.work_save_changes
import no.timnor.app.shared.generated.resources.remove_work
import no.timnor.app.shared.ui.theme.timnorSpacing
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
    if (periodRegistration) {
        if (hasSelectedProject && periodDates.isNotEmpty() && !hasScheduledDays) {
            Text(
                stringResource(Res.string.work_period_no_regular_days),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Button(
            onClick = { onSubmitPeriod(periodDates) },
            enabled = hasScheduledDays,
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
        ) { Text(stringResource(Res.string.work_period_submit)) }
    } else {
        val saveColors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        if (isEditing) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.timnorSpacing.small),
            ) {
                Button(
                    onClick = onDelete,
                    modifier = Modifier.size(56.dp).testTag("delete-work"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                    shape = MaterialTheme.shapes.medium,
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.delete),
                        contentDescription = stringResource(Res.string.remove_work),
                    )
                }
                Button(
                    onClick = onSave,
                    enabled = canSave,
                    modifier = Modifier.weight(1f).testTag("save-work"),
                    shape = MaterialTheme.shapes.medium,
                    colors = saveColors,
                ) {
                    Icon(painter = painterResource(Res.drawable.done), contentDescription = null)
                    Spacer(Modifier.width(MaterialTheme.timnorSpacing.small))
                    Text(stringResource(Res.string.work_save_changes))
                }
            }
        } else {
            Button(
                onClick = onSave,
                enabled = canSave,
                modifier = Modifier.fillMaxWidth().testTag("save-work"),
                shape = MaterialTheme.shapes.medium,
                colors = saveColors,
            ) {
                Icon(painter = painterResource(Res.drawable.done), contentDescription = null)
                Spacer(Modifier.width(MaterialTheme.timnorSpacing.small))
                Text(stringResource(Res.string.done))
            }
        }
    }
}
