# compose.md

## Purpose

This guide defines Jetpack Compose-specific implementation rules for this
codebase. It complements the design system and architecture guides.

---

## Composable Structure

* Prefer stateless composables that take state + event lambdas.
* Split large composables into smaller, reusable pieces.
* Keep composables focused and readable.
* Use `Modifier` parameters and pass them through.

---

## State Management

* Use ViewModel + `StateFlow` for screen state.
* Expose intent methods from ViewModels (e.g. `loadData`, `onToggle`).
* Do not store `Context` or `NavController` in ViewModels.
* Prefer a single immutable `UiState` data class per ViewModel.

---

## Collecting State

* Use `collectAsStateWithLifecycle` when available.
* Otherwise use `collectAsState` from Compose runtime.
* Avoid collecting the same flow in multiple places.
* Use `derivedStateOf` for derived UI values.

---

## Side Effects

* Use `LaunchedEffect` for one-time or key-based effects.
* Use `rememberCoroutineScope` for user-triggered actions.
* Avoid side effects in the body of a composable.

---

## Navigation

* Use one `AppNavHost`/`NavDisplay` with serializable `AppRoute` entry keys.
* Navigate via `Navigator` or explicit callbacks.
* Do not use raw string routes.
* Resolve and clamp `AppRoute.MonthView` arguments inside `AppNavHost`.

---

## Async and Lifecycle

* Keep async work in ViewModels.
* Use `viewModelScope` for background work.
* In UI, cancel or restart work by keying effects.

---

## Error Handling

* Keep errors in ViewModel state.
* Render error UI in composables based on state.
* Use snackbars for transient messages only.

---

## Performance

* Avoid rebuilding large UI trees unnecessarily.
* Use `remember` for expensive computations.
* Prefer `LazyColumn`/`LazyRow` for long lists.
* Keep recomposition scopes small and explicit.

---

## Theming

* Always use `MaterialTheme.colorScheme`, `MaterialTheme.typography`, and
  `MaterialTheme.shapes`.
* Do not hardcode colors or text styles.
* Follow the design system tokens.

---

## Accessibility

* Provide `contentDescription` for meaningful icons.
* Prefer `Modifier.semantics` when needed.
* Keep touch targets at least 48dp.
