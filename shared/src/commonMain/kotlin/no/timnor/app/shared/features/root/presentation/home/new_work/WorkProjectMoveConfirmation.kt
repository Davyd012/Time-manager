package no.timnor.app.shared.features.root.presentation.home.new_work

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import no.timnor.app.shared.data.persistence.WorkProjectMove
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.cancel
import no.timnor.app.shared.generated.resources.move_work_cloud_title
import no.timnor.app.shared.generated.resources.move_work_cloud_description
import no.timnor.app.shared.generated.resources.move_work_cloud_confirm
import no.timnor.app.shared.generated.resources.move_work_local_title
import no.timnor.app.shared.generated.resources.move_work_local_description
import no.timnor.app.shared.generated.resources.move_work_local_confirm
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun WorkProjectMoveConfirmation(
    move: WorkProjectMove,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val toCloud = move == WorkProjectMove.TO_CLOUD
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (toCloud) Res.string.move_work_cloud_title else Res.string.move_work_local_title)) },
        text = { Text(stringResource(if (toCloud) Res.string.move_work_cloud_description else Res.string.move_work_local_description)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(if (toCloud) Res.string.move_work_cloud_confirm else Res.string.move_work_local_confirm))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel)) } },
    )
}
