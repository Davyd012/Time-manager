package no.timnor.app.shared.features.shared_hours.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import no.timnor.app.shared.generated.resources.*
import no.timnor.app.shared.ui.theme.timnorDimensions
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlinx.coroutines.delay


enum class PlannorHint(val key: String) {
    SignIn("sign-in-v1"), ProjectActions("project-actions-v1"), Sync("project-sync-v1"),
    HomeHours("home-hours-v1"), StopwatchProject("stopwatch-project-v1"),
}

internal data class SpotlightAnchor(
    val kind: PlannorHint,
    val bounds: Rect?,
    val auto: Boolean,
)

@Stable
class PlannorSpotlightState(
    private val readDismissed: (String) -> Boolean,
    private val writeDismissed: (String) -> Unit,
) {
    internal val anchors = mutableStateMapOf<Any, SpotlightAnchor>()
    internal val dismissed = mutableStateMapOf<PlannorHint, Boolean>().apply {
        PlannorHint.entries.forEach { put(it, readDismissed(it.key)) }
    }
    internal var active by mutableStateOf<Any?>(null)
    internal var manual by mutableStateOf(false)
    var isShowing by mutableStateOf(false)
        internal set

    fun dismiss() {
        val kind = active?.let { anchors[it]?.kind }
        if (kind != null && dismissed[kind] != true) {
            dismissed[kind] = true
            writeDismissed(kind.key)
        }
        active = null
        manual = false
    }

    internal fun open(kind: PlannorHint) {
        val key = anchors.entries.firstOrNull { it.value.kind == kind }?.key ?: return
        active = key
        manual = true
    }
}

val LocalPlannorSpotlight = staticCompositionLocalOf<PlannorSpotlightState?> { null }

/** Registers only the actual laid-out target. Disposed/recycled rows cannot leave stale anchors. */
@Composable
fun plannorHintAnchor(
    kind: PlannorHint,
    enabled: Boolean = true,
    auto: Boolean = enabled,
): Modifier {
    val state = LocalPlannorSpotlight.current ?: return Modifier
    val token = remember(kind) { Any() }
    var bounds by remember(token, enabled) { mutableStateOf<Rect?>(null) }
    DisposableEffect(state, token, enabled) {
        if (enabled) state.anchors[token] = SpotlightAnchor(kind, bounds, auto)
        onDispose { state.anchors.remove(token) }
    }
    SideEffect {
        if (enabled) state.anchors[token] = SpotlightAnchor(kind, bounds, auto)
    }
    if (!enabled) return Modifier
    return Modifier.onGloballyPositioned { coordinates ->
        val rect = coordinates.boundsInRoot()
        // Do not interrupt a scroll with a partly clipped/off-screen target.
        bounds = rect.takeIf {
            coordinates.isAttached && it.width >= coordinates.size.width - 1 &&
                it.height >= coordinates.size.height - 1 && it.width > 0 && it.height > 0
        }
    }
}

@Composable
internal fun PlannorHint.title(): String = stringResource(when (this) {
    PlannorHint.SignIn -> Res.string.plannor_hint_sign_in_title
    PlannorHint.ProjectActions -> Res.string.plannor_hint_projects_title
    PlannorHint.Sync -> Res.string.plannor_hint_sync_title
    PlannorHint.HomeHours -> Res.string.home_hint_title
    PlannorHint.StopwatchProject -> Res.string.stopwatch_hint_title
})

@Composable
internal fun PlannorHint.body(): String = stringResource(when (this) {
    PlannorHint.SignIn -> Res.string.plannor_hint_sign_in_body
    PlannorHint.ProjectActions -> Res.string.plannor_hint_projects_body
    PlannorHint.Sync -> Res.string.plannor_hint_sync_body
    PlannorHint.HomeHours -> Res.string.home_hint_body
    PlannorHint.StopwatchProject -> Res.string.stopwatch_hint_body
})

/** Reopen guidance without resetting any dismissal or modifying account/project data. */
@Composable
fun PlannorSpotlightHelpButton() {
    val controller = LocalPlannorSpotlight.current ?: return
    val options = controller.anchors.values.map { it.kind }.distinct().sortedBy { it.ordinal }
    var menu by remember { mutableStateOf(false) }
    if (options.isEmpty()) return
    Box {
        IconButton(onClick = {
            if (options.size == 1) controller.open(options.single()) else menu = true
        }, modifier = Modifier.sizeIn(minWidth = MaterialTheme.timnorDimensions.minTouchTarget, minHeight = MaterialTheme.timnorDimensions.minTouchTarget).testTag("plannor-spotlight-help")) {
            Icon(painterResource(Res.drawable.plannor_help_24), stringResource(Res.string.plannor_hint_help))
        }
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            options.forEach { kind ->
                DropdownMenuItem(text = { Text(kind.title()) }, onClick = {
                    menu = false
                    controller.open(kind)
                })
            }
        }
    }
}

/** Place at the application root, above navigation, without changing screen measurements. */
@Composable
fun PlannorSpotlightHost(
    state: PlannorSpotlightState,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val keyboard = WindowInsets.ime.getBottom(density) > 0
    val safe = WindowInsets.safeDrawing
    var root by remember { mutableStateOf<Rect?>(null) }
    val candidates = state.anchors.entries
        .filter { (_, anchor) ->
            val b = anchor.bounds
            val r = root
            b != null && r != null && b.left >= r.left && b.top >= r.top && b.right <= r.right + 1 && b.bottom <= r.bottom + 1 &&
                anchor.auto && state.dismissed[anchor.kind] != true
        }
        .sortedBy { it.value.kind.ordinal }
    val activeAnchor = state.active?.let { state.anchors[it] }
    val rootRect = root
    val target = activeAnchor?.bounds?.let { bounds ->
        rootRect?.let { area ->
            Rect(bounds.left - area.left, bounds.top - area.top, bounds.right - area.left, bounds.bottom - area.top)
                .takeIf { it.left >= 0 && it.top >= 0 && it.right <= area.width + 1 && it.bottom <= area.height + 1 }
        }
    }
    LaunchedEffect(keyboard, rootRect, state.active, activeAnchor, candidates.map { it.key }) {
        if (keyboard) {
            // A focused text field takes precedence. Do not record as dismissed.
            state.active = null
            state.manual = false
        } else if (state.active != null && (activeAnchor == null || (!state.manual && target == null))) {
            state.active = null
            state.manual = false
        } else if (state.active == null && rootRect != null) {
            // Let navigation/scroll measurements settle before presenting guidance.
            val candidate = candidates.firstOrNull()?.key
            if (candidate != null) {
                delay(250)
                if (state.active == null && state.anchors[candidate]?.auto == true) state.active = candidate
            }
        }
    }
    val showing = !keyboard && rootRect != null && activeAnchor != null &&
        (target != null || state.manual)
    SideEffect { state.isShowing = showing }
    CompositionLocalProvider(LocalPlannorSpotlight provides state) {
        Box(Modifier.fillMaxSize().onGloballyPositioned { root = it.boundsInRoot() }) {
            Box(Modifier.fillMaxSize().then(if (showing) Modifier.clearAndSetSemantics {} else Modifier)) {
                content()
            }
            if (showing) {
                SpotlightOverlay(requireNotNull(activeAnchor).kind, target, safe, state::dismiss)
            }
        }
    }
}
