package no.timnor.app.shared.features.shared_hours.presentation

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import no.timnor.app.shared.generated.resources.Res
import no.timnor.app.shared.generated.resources.done
import no.timnor.app.shared.generated.resources.plannor_help_24
import no.timnor.app.shared.generated.resources.plannor_close_24
import no.timnor.app.shared.generated.resources.plannor_hint_close
import no.timnor.app.shared.generated.resources.plannor_hint_done
import no.timnor.app.shared.ui.theme.timnorDimensions
import no.timnor.app.shared.ui.theme.timnorSpacing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SpotlightCard(kind: PlannorHint, title: String, body: String, onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val spacing = MaterialTheme.timnorSpacing
    val dimensions = MaterialTheme.timnorDimensions
    val focusRequester = remember { FocusRequester() }
    var placed by remember { mutableStateOf(false) }
    LaunchedEffect(placed) {
        if (placed) focusRequester.requestFocus()
    }
    Surface(
        modifier = Modifier.fillMaxWidth().semantics { paneTitle = title }
            .onGloballyPositioned { placed = it.isAttached }
            .pointerInput(Unit) { detectTapGestures {} },
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainerHigh,
    ) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(spacing.medium),
            verticalArrangement = Arrangement.spacedBy(spacing.small)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = MaterialTheme.shapes.medium,
                    color = if (kind == PlannorHint.Sync) colors.tertiaryContainer else colors.primaryContainer) {
                    Icon(painterResource(if (kind == PlannorHint.Sync) Res.drawable.done else Res.drawable.plannor_help_24),
                        contentDescription = null,
                        modifier = Modifier.padding(spacing.small).size(dimensions.standardIcon),
                        tint = if (kind == PlannorHint.Sync) colors.onTertiaryContainer else colors.onPrimaryContainer)
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onDismiss,
                    modifier = Modifier.focusRequester(focusRequester).sizeIn(minWidth = dimensions.minTouchTarget, minHeight = dimensions.minTouchTarget).testTag("plannor-spotlight-close")) {
                    Icon(painterResource(Res.drawable.plannor_close_24), stringResource(Res.string.plannor_hint_close))
                }
            }
            Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
            Text(body, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            Button(onClick = onDismiss, modifier = Modifier.align(Alignment.End).sizeIn(minHeight = dimensions.minTouchTarget)
                .testTag("plannor-spotlight-done")) {
                Text(stringResource(Res.string.plannor_hint_done))
            }
        }
    }
}
