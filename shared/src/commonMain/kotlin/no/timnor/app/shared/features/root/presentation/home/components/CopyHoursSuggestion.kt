package no.timnor.app.shared.features.root.presentation.home.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.delay
import no.timnor.app.shared.features.root.domain.CopyHoursFeedback
import no.timnor.app.shared.features.root.domain.TimnorHomeUiState
import no.timnor.app.shared.features.root.domain.TimnorHomeViewModel
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.work_copy_from_day
import no.timnor.app.shared.generated.resources.work_copy_yesterday
import no.timnor.app.shared.generated.resources.work_copy_success
import no.timnor.app.shared.generated.resources.storage_error
import no.timnor.app.shared.ui.theme.timnorSpacing
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CopyHoursSuggestion(state: TimnorHomeUiState, viewModel: TimnorHomeViewModel) {
    LaunchedEffect(viewModel) {
        while (true) {
            viewModel.refreshCopyDate()
            delay(30_000)
        }
    }
    LaunchedEffect(state.copyHoursFeedback) {
        if (state.copyHoursFeedback == CopyHoursFeedback.COPIED) {
            delay(3_000)
            viewModel.clearCopyHoursFeedback()
        }
    }
    val source = remember(state.works, state.projects, state.today, state.selectedCalendarDate) {
        state.copyHoursSource
    }
    val feedback = state.copyHoursFeedback
    if (source == null && feedback == null) return

    Column(Modifier.padding(horizontal = MaterialTheme.timnorSpacing.medium)) {
        if (source != null && feedback != CopyHoursFeedback.COPIED) {
            TextButton(onClick = viewModel::copyHoursToToday, enabled = !state.copyHoursInProgress) {
                val label = if (state.selectedCalendarDate == state.today) {
                    Res.string.work_copy_yesterday
                } else {
                    Res.string.work_copy_from_day
                }
                Text(stringResource(label))
            }
        }
        if (feedback != null) {
            val failed = feedback == CopyHoursFeedback.STORAGE_ERROR
            Text(
                text = stringResource(if (failed) Res.string.storage_error else Res.string.work_copy_success),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.bodyMedium,
                color = if (failed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
