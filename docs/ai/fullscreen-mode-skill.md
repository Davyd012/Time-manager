# Skill: Fullscreen And System Bars

Use this note when changing Android fullscreen behavior, immersive mode, edge-to-edge layout, system bars, display cutouts, dialog windows, or top/bottom inset padding.

This guide is intentionally general. Treat concrete file names in a codebase as implementation details; first identify the app's current single owner for window/system-bar policy, then apply the rules below.

## Core Concepts

Android fullscreen behavior has three separate concerns:

- Edge-to-edge layout: content is allowed to draw behind system bars.
- System bar visibility: status and navigation bars are visible, transparent, transient, or hidden.
- Inset compensation: Compose content adds padding where interactive or readable UI must avoid bars, cutouts, navigation areas, or the IME.

Do not treat these as one setting. An app can be edge-to-edge with a visible status bar, immersive with transient bars, or mostly normal with only specific dialogs drawing edge-to-edge.

## Recommended Ownership

- Keep activity-level window policy centralized in the main `Activity` or a small window controller/helper called by the activity.
- Reapply immersive fullscreen from lifecycle/focus points when required, because Android can reveal system bars after focus changes, dialogs, gestures, or app switches.
- Keep screen-level layout compensation in Compose. Screens should decide which content needs `WindowInsets` padding.
- Keep dialog/window policy local to the dialog only when the dialog creates its own platform window and must match the activity's fullscreen behavior.
- Do not hide or show system bars from random feature composables unless the product behavior for that specific screen genuinely differs.

## Immersive Fullscreen Pattern

Use immersive fullscreen when the product needs all available pixels and system chrome would interfere with the primary experience.

Typical activity setup:

```kotlin
private fun applyImmersiveFullscreen() {
    WindowCompat.setDecorFitsSystemWindows(window, false)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        window.attributes = window.attributes.apply {
            layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
    }

    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
    }

    WindowCompat.getInsetsController(window, window.decorView).apply {
        systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        hide(WindowInsetsCompat.Type.systemBars())
    }
}
```

Call it from `onCreate`. If the app must remain immersive after interruptions, also call it from `onResume` and when window focus returns.

## Edge-To-Edge With Visible Status Bar

Prefer this for most apps with standard reading, settings, forms, lists, search, navigation, or content where OS context is useful.

Typical activity setup:

```kotlin
private fun applyEdgeToEdgeWithVisibleBars() {
    WindowCompat.setDecorFitsSystemWindows(window, false)
    val useDarkSystemBarIcons = !isDarkTheme

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        window.attributes = window.attributes.apply {
            layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT
        }
    }

    WindowCompat.getInsetsController(window, window.decorView).apply {
        show(WindowInsetsCompat.Type.systemBars())
        isAppearanceLightStatusBars = useDarkSystemBarIcons
        isAppearanceLightNavigationBars = useDarkSystemBarIcons
    }
}
```

In Compose, let top app bars, `Scaffold`, and `WindowInsets` handle safe placement instead of manually hiding the bars.

## Decision Rule

Choose immersive fullscreen only when at least one is true:

- The app is a game, media viewer, kiosk-style flow, reading mode, camera/map/canvas, or presentation-style experience.
- Top or bottom system bars materially reduce the value of the main interaction.
- The design intentionally uses transient bars by swipe and has been tested with bars temporarily visible.

Keep the status bar visible when any of these are true:

- The screen is a normal app workflow: settings, search, lists, forms, account, onboarding, dialogs, or admin-style UI.
- Users benefit from clock, battery, connectivity, notifications, or OS context.
- The screen has important top controls that would need manual cutout/status-bar compensation.
- The app does not have a clear product reason to hide system bars.

Default to visible status bar plus edge-to-edge unless immersive mode is part of the product experience. Fullscreen has ongoing maintenance cost: every top and bottom surface must be checked against cutouts, transient bars, gesture navigation, three-button navigation, and IME behavior.

## Compose Insets

Use Compose `WindowInsets` APIs for layout compensation:

- `WindowInsets.statusBars` for top content that must avoid a visible status bar.
- `WindowInsets.safeDrawing` when content must avoid system bars and cutouts.
- `WindowInsets.navigationBars` for bottom controls that must avoid navigation.
- `imePadding()` for keyboard-aware panels and text input.
- `Scaffold` inner padding for content below Compose-managed top/bottom bars.

Do not apply every inset everywhere. Apply only the inset required by that container.

Common patterns:

```kotlin
Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
Modifier.windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
Modifier.imePadding()
```

`Scaffold` padding and raw `WindowInsets` padding solve different problems. `Scaffold` offsets content around Compose bars. `WindowInsets` offsets content around platform bars, cutouts, navigation, and IME.

## Display Cutouts

If content draws behind the status bar or into short edges, test with a display cutout profile.

- Use `LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES` only when the UI is designed for it.
- If the status bar remains visible, `LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT` is usually enough.
- Prefer `WindowInsets.safeDrawing` or `WindowInsets.displayCutout` over storing global status-bar height where possible.
- If a legacy app stores a global `statusBarHeight`, document exactly when it is populated and avoid applying it blindly.

## Dialogs And Sheets

Compose `Dialog` and some bottom sheets create their own window. Activity-level fullscreen settings may not automatically apply to that window.

For dialogs that must match immersive fullscreen:

- Set `DialogProperties(decorFitsSystemWindows = false)` when the dialog should draw edge-to-edge.
- Apply cutout and system-bar policy to the dialog window from inside the dialog.
- Keep dim, scrim, and top/bottom padding intentional, because the dialog is now responsible for safe placement.

For normal dialogs:

- Keep `decorFitsSystemWindows = true` or the default behavior.
- Do not hide bars just because the host activity is immersive.
- Use Material 3 dialog/sheet components and theme tokens.

## Navigation Bar And IME

Fullscreen and edge-to-edge behavior often break at the bottom first.

- Bottom action rows should use navigation-bar padding when bars can overlap them.
- Text input surfaces should combine navigation-bar padding with `imePadding()` when the keyboard can cover content.
- Test gesture navigation and three-button navigation; they can expose different bottom inset behavior.
- Transient navigation bars can appear after a swipe even when immersive mode hides them.

## Change Checklist

Before changing system-bar behavior:

1. Find the central window/fullscreen owner.
2. Decide whether the product needs immersive fullscreen or visible status bar edge-to-edge.
3. Check activity lifecycle/focus reapplication if immersive mode must persist.
4. Check dialog windows and sheets separately.
5. Audit top-edge UI for status-bar and cutout overlap.
6. Audit bottom-edge UI for navigation-bar and IME overlap.
7. Test API 28+ for display cutouts.
8. Test API 30+ for modern insets/controller behavior.
9. Test at least one older supported API if legacy flags are still used.
10. Test with transient bars revealed by swipe.

## Pitfalls

- `WindowCompat.setDecorFitsSystemWindows(window, false)` does not hide bars. It only lets content draw behind them.
- `hide(WindowInsetsCompat.Type.systemBars())` hides both status and navigation bars. Use narrower types when only one bar should change.
- XML fullscreen flags and manifest metadata may be overridden by runtime window code.
- Setting status-bar color is irrelevant if the status bar is hidden, but important when it is visible or transparent.
- Global status-bar height variables become stale or wrong across configuration changes, dialog windows, and devices without cutouts.
- Manual top padding can double up with `Scaffold` padding or `WindowInsets` padding.
- Hardcoded top offsets are fragile. Prefer measured insets and theme spacing tokens.
