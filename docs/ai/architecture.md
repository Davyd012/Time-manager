# architecture.md

## Purpose

Define a predictable Jetpack Compose + ViewModel architecture that scales and
keeps UI, state, and data access separated.

---

## Core Principles

* UI is a pure function of state.
* ViewModels hold state and expose intent methods.
* Data access is behind repositories and services.
* Navigation uses typed routes via `AppRoute` and `Navigator`.
* Route argument parsing happens in `AppNavHost` only.

---

## Layers

### UI Layer (Compose)

* Stateless composables where possible.
* Small composables, clear composition.
* No business logic in composables.
* No direct database or network calls.
* Collect each screen's immutable state once with `collectAsStateWithLifecycle`.

### ViewModel Layer

* Owns UI state for a feature or screen.
* Exposes intent methods (e.g. `loadData`, `submit`, `refresh`).
* Uses `StateFlow`/`MutableStateFlow` for state.
* Does not depend on `Context`, `NavController`, or `Composable` APIs.

### Data Layer

* Repository interfaces define contracts.
* Implementations wrap database, Retrofit, or other services.
* ViewModels depend on interfaces, not concrete services.

---

## Dependency Injection

* `DIContainer` owns app-wide dependencies.
* ViewModels are created through factories in `navigation/ViewModelFactories.kt`.
* `AppNavHost` wires ViewModels with `viewModel(factory = ...)`.
* Avoid creating ViewModels inside leaf composables.

---

## State Management

* Each ViewModel exposes a single `UiState` data class.
* Use immutable state with `copy`.
* Prefer explicit states for loading and error.

Example state types:

* `Initial`
* `Loading`
* `Loaded`
* `Error`

---

## Navigation

* Use `AppNavHost` for navigation setup.
* Routes are typed in `navigation/NavRoutes.kt` using `AppRoute`.
* Use `Navigator` for root navigation and `PageNavigator` for page switching.
* Resolve and validate `AppRoute.MonthView` arguments inside `AppNavHost` only.
* Composables call navigation via injected callbacks or Navigator wrappers.

---

## Testing

* ViewModels are unit-tested with fake repositories.
* Composables are tested with Compose UI tests and fake ViewModels.
* Navigation is tested by verifying ViewModel intents or Navigator usage.

---

## Common Anti-Patterns

* ViewModels calling navigation APIs directly.
* Composables pushing raw string routes.
* Route parsing outside `AppNavHost`.
* Database or network calls inside composables.
* `Context` stored in ViewModels.

---

## File Organization Guidelines

* `features/<feature>/presentation` for composables and screens.
* `features/<feature>/domain` for ViewModels and state.
* `features/<feature>/data` for repositories and data sources.
* `navigation/` for `AppNavHost`, routes, and navigators.
* `ui/theme` for theme tokens and typography.

---

## Adoption Checklist

* All navigation goes through `AppRoute` and `Navigator`.
* All screens receive typed args from `AppNavHost`.
* ViewModels take repositories/services, not concrete UI types.
* Composables do not handle side effects directly.
