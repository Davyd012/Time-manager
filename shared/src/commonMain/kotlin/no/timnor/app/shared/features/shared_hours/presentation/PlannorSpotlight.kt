package no.timnor.app.shared.features.shared_hours.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import no.timnor.app.shared.generated.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester

import no.timnor.app.shared.generated.resources.home_hint_title
import no.timnor.app.shared.generated.resources.home_hint_body
import no.timnor.app.shared.generated.resources.stopwatch_hint_title
import no.timnor.app.shared.generated.resources.stopwatch_hint_body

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
private fun PlannorHint.title(): String = stringResource(when (this) {
    PlannorHint.SignIn -> Res.string.plannor_hint_sign_in_title
    PlannorHint.ProjectActions -> Res.string.plannor_hint_projects_title
    PlannorHint.Sync -> Res.string.plannor_hint_sync_title
    PlannorHint.HomeHours -> Res.string.home_hint_title
    PlannorHint.StopwatchProject -> Res.string.stopwatch_hint_title
})

@Composable
private fun PlannorHint.body(): String = stringResource(when (this) {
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
        }, modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp).testTag("plannor-spotlight-help")) {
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

@Composable
private fun SpotlightOverlay(
    kind: PlannorHint,
    anchor: Rect?,
    safe: WindowInsets,
    onDismiss: () -> Unit,
) {
    val title = kind.title()
    val body = kind.body()
    val colors = MaterialTheme.colorScheme
    val radius = 12.dp
    SubcomposeLayout(Modifier.fillMaxSize().testTag("plannor-spotlight")) { constraints ->
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val horizontal = 16.dp.roundToPx()
        val gap = 12.dp.roundToPx()
        val safeTop = (safe.getTop(this) + 8.dp.roundToPx()).coerceAtMost(height)
        val safeBottom = (height - safe.getBottom(this) - 8.dp.roundToPx()).coerceAtLeast(safeTop)
        val safeLeft = safe.getLeft(this, layoutDirection) + horizontal
        val safeRight = width - safe.getRight(this, layoutDirection) - horizontal
        val availableWidth = (safeRight - safeLeft).coerceAtLeast(0)
        val cardWidth = minOf(availableWidth, 420.dp.roundToPx())
        val availableHeight = safeBottom - safeTop
        val padded = anchor?.let {
            val p = 5.dp.toPx()
            Rect((it.left - p).coerceAtLeast(0f), (it.top - p).coerceAtLeast(0f),
                (it.right + p).coerceAtMost(width.toFloat()), (it.bottom + p).coerceAtMost(height.toFloat()))
        }
        // Measure once at safe full height to find actual content height (including Dynamic Type).
        val cardConstraints = Constraints(minWidth = cardWidth, maxWidth = cardWidth, maxHeight = availableHeight)
        val natural = subcompose("natural") {
            SpotlightCard(kind, title, body, onDismiss)
        }.single().measure(cardConstraints)
        val placement = if (padded == null) SpotlightPlacement(safeTop, availableHeight, SpotlightSide.SafeCenter)
        else spotlightPlacement(safeTop, safeBottom, padded.top.roundToInt(), padded.bottom.roundToInt(),
            gap, natural.height, 210.dp.roundToPx())
        // In a tight landscape or oversized-font viewport, constrain a scrollable card or center it
        // within the safe rectangle instead of placing it under the status/navigation bar.
        val card = if (natural.height <= placement.maxHeight) natural else {
            subcompose("bounded") { SpotlightCard(kind, title, body, onDismiss) }.single()
                .measure(cardConstraints.copy(maxHeight = placement.maxHeight))
        }
        val x = safeLeft + (availableWidth - card.width) / 2
        val y = when (placement.side) {
            SpotlightSide.Above -> (padded!!.top.roundToInt().coerceIn(safeTop, safeBottom) - gap - card.height)
                .coerceIn(safeTop, safeBottom - card.height)
            SpotlightSide.Below -> placement.y.coerceIn(safeTop, safeBottom - card.height)
            SpotlightSide.SafeCenter -> safeTop + (availableHeight - card.height) / 2
        }
        val scrim = subcompose("scrim") {
            Canvas(Modifier.fillMaxSize().pointerInput(onDismiss) { detectTapGestures { onDismiss() } }) {
                val path = Path().apply {
                    fillType = PathFillType.EvenOdd
                    addRect(Rect(0f, 0f, size.width, size.height))
                    padded?.let { addRoundRect(androidx.compose.ui.geometry.RoundRect(it,
                        CornerRadius(radius.toPx()))) }
                }
                drawPath(path, Color.Black.copy(alpha = .57f))
                padded?.let {
                    drawRoundRect(colors.primary, it.topLeft, it.size, CornerRadius(radius.toPx()),
                        style = Stroke(1.5.dp.toPx()))
                    if (placement.side != SpotlightSide.SafeCenter) {
                        val edge = if (placement.side == SpotlightSide.Above) y + card.height.toFloat() else y.toFloat()
                        val direction = if (placement.side == SpotlightSide.Above) 1 else -1
                        val cx = it.center.x.coerceIn(x + 20.dp.toPx(), (x + card.width - 20.dp.toPx()).coerceAtLeast(x + 20.dp.toPx()))
                        val arrow = Path().apply {
                            moveTo(cx - 9.dp.toPx(), edge)
                            lineTo(cx, edge + direction * 8.dp.toPx())
                            lineTo(cx + 9.dp.toPx(), edge)
                            close()
                        }
                        drawPath(arrow, colors.surfaceContainerHigh)
                    }
                }
            }
        }.single().measure(Constraints.fixed(width, height))
        layout(width, height) {
            scrim.place(0, 0)
            card.place(x, y)
        }
    }
}

@Composable
private fun SpotlightCard(kind: PlannorHint, title: String, body: String, onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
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
        tonalElevation = 3.dp,
        shadowElevation = 6.dp,
    ) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = MaterialTheme.shapes.medium,
                    color = if (kind == PlannorHint.Sync) colors.tertiaryContainer else colors.primaryContainer) {
                    Icon(painterResource(if (kind == PlannorHint.Sync) Res.drawable.done else Res.drawable.plannor_help_24),
                        contentDescription = null,
                        modifier = Modifier.padding(10.dp).size(24.dp),
                        tint = if (kind == PlannorHint.Sync) colors.onTertiaryContainer else colors.onPrimaryContainer)
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onDismiss,
                    modifier = Modifier.focusRequester(focusRequester).sizeIn(minWidth = 48.dp, minHeight = 48.dp).testTag("plannor-spotlight-close")) {
                    Icon(painterResource(Res.drawable.plannor_close_24), stringResource(Res.string.plannor_hint_close))
                }
            }
            Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
            Text(body, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            Button(onClick = onDismiss, modifier = Modifier.align(Alignment.End).sizeIn(minHeight = 48.dp)
                .testTag("plannor-spotlight-done")) {
                Text(stringResource(Res.string.plannor_hint_done))
            }
        }
    }
}
