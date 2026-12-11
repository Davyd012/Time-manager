package no.timnor.app.shared.features.root.presentation.home.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.delay
import no.timnor.app.shared.features.root.domain.CopyHoursFeedback
import no.timnor.app.shared.features.root.domain.TimnorHomeUiState
import no.timnor.app.shared.features.root.domain.TimnorHomeViewModel
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.content_copy
import no.timnor.app.shared.generated.resources.work_copy_to_today
import no.timnor.app.shared.generated.resources.work_copy_success
import no.timnor.app.shared.generated.resources.storage_error
import no.timnor.app.shared.ui.theme.timnorSpacing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CopyHoursSuggestion(state: TimnorHomeUiState, viewModel: TimnorHomeViewModel) {
    CopyHoursEffects(state.copyHoursFeedback, viewModel)
    val showButton = rememberCopyHoursVisible(state)
    val feedback = state.copyHoursFeedback
    if (!showButton && feedback == null) return

    Column(Modifier.padding(horizontal = MaterialTheme.timnorSpacing.medium)) {
        if (showButton) {
            TextButton(onClick = viewModel::copyHoursToToday, enabled = !state.copyHoursInProgress) {
                Text(stringResource(Res.string.work_copy_to_today))
            }
        }
        feedback?.let {
            CopyHoursMessage(
                feedback = it,
                color = if (it == CopyHoursFeedback.STORAGE_ERROR) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
    }
}

@Composable
internal fun CopyHoursEffects(feedback: CopyHoursFeedback?, viewModel: TimnorHomeViewModel) {
    LaunchedEffect(viewModel) {
        while (true) {
            viewModel.refreshCopyDate()
            delay(30_000)
        }
    }
    LaunchedEffect(feedback, viewModel) {
        if (feedback == CopyHoursFeedback.COPIED) {
            delay(3_000)
            viewModel.clearCopyHoursFeedback()
        }
    }
}

@Composable
internal fun rememberCopyHoursVisible(state: TimnorHomeUiState): Boolean {
    val source = remember(state.works, state.projects, state.today, state.selectedCalendarDate) {
        state.copyHoursSource
    }
    return source != null && state.copyHoursFeedback != CopyHoursFeedback.COPIED
}

@Composable
internal fun HomeCopyHoursAction(
    showButton: Boolean,
    inProgress: Boolean,
    feedback: CopyHoursFeedback?,
    onCopy: () -> Unit,
) {
    val spacing = MaterialTheme.timnorSpacing
    Column(
        Modifier.fillMaxWidth()
            .padding(start = spacing.medium, end = spacing.medium, bottom = spacing.small),
    ) {
        if (showButton) {
            OutlinedButton(
                onClick = onCopy,
                enabled = !inProgress,
                modifier = Modifier.fillMaxWidth().testTag("home-copy-hours"),
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            ) {
                Icon(
                    painter = painterResource(Res.drawable.content_copy),
                    contentDescription = null,
                    modifier = Modifier.size(ButtonDefaults.IconSize),
                )
                Spacer(Modifier.width(spacing.small))
                Text(stringResource(Res.string.work_copy_to_today))
            }
        }
        feedback?.let { CopyHoursMessage(it) }
    }
}

@Composable
private fun CopyHoursMessage(feedback: CopyHoursFeedback, color: Color = LocalContentColor.current) {
    Text(
        text = stringResource(
            if (feedback == CopyHoursFeedback.STORAGE_ERROR) Res.string.storage_error else Res.string.work_copy_success,
        ),
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        style = MaterialTheme.typography.bodyMedium,
        color = color,
    )
}
