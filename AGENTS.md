# AGENTS.md

## Purpose

This project enforces a strict, scalable Material 3 design system and a
predictable Jetpack Compose + ViewModel architecture.

Agents must generate production-quality Kotlin/Compose code that is consistent,
readable, theme-driven, and aligned with the architecture guidelines.

When unsure about UI decisions, consult:

`/docs/ai/design-system.md`

When unsure about architectural decisions, consult:

`/docs/ai/architecture.md`

When unsure about Compose implementation details, consult:

`/docs/ai/compose.md`

When structuring composables and folders, consult:

`/docs/ai/compose-smaller-composables.md`

When working on animations, consult:

`/docs/ai/compose-animations.md`

When working on tests, consult:

`/docs/ai/compose-testing.md`

When working on localization, consult:

`/docs/ai/compose-localization.md`

Do not invent visual styles, architecture patterns, or testing approaches
outside these docs.

---

## Android Release Builds

Use BuildShare at
`C:\Users\david\Development\development\apps_in_progress\builder` to build
and share Android release APKs to the configured Telegram channel. From the
repository root in Windows Command Prompt:

```cmd
"C:\Users\david\Development\development\apps_in_progress\builder\.venv\Scripts\python.exe" -m buildshare.cli enqueue --project . --profile Release
```

After a successful Android debug app build during a task, enqueue this release
build. Do not enqueue it if the debug build failed or was not run. Also use
BuildShare when explicitly asked to build and publish a release APK. Do not run
a separate Gradle release build for the same request.

The command queues work and returns a build ID; acceptance does not mean the
build or Telegram upload succeeded. Report the queued status accurately. Check
BuildShare's build history and logs for the result when completion is required.
If the Release profile, signing verification, or Telegram configuration blocks
the workflow, report the issue; do not claim the APK was published. BuildShare
shares to Telegram, not an app store. See the builder's README for setup and
`retry-upload` instructions. The release signing configuration depends on `app/signing.properties`;
verify the signing setup before describing the APK as production-signed.

### Flutter BuildShare Example

Sauda Services uses the `Release ARM64` profile, which runs
`flutter build apk --target-platform android-arm64 --split-per-abi`.
To queue that Flutter project's release from Windows Command Prompt:

```cmd
"C:\Users\david\Development\development\apps_in_progress\builder\.venv\Scripts\python.exe" -m buildshare.cli enqueue --project sauda_services_app --profile "Release ARM64"
```

---

## Non-Negotiable Rules

### Never Hardcode Styling

Do NOT use:

* `Color(...)` or `Color.*`
* Inline `TextStyle(...)`
* Random `RoundedCornerShape(...)`
* Arbitrary spacing values

Always use the theme and design tokens.

---

### Always Access Theme via MaterialTheme

Correct:

```kotlin
MaterialTheme.colorScheme.primary
MaterialTheme.colorScheme.surface
MaterialTheme.typography.titleMedium
MaterialTheme.shapes.medium
```

Avoid:

```kotlin
Color(0xFF123456)
TextStyle(fontSize = 18.sp)
RoundedCornerShape(12.dp)
```

---

## Material 3 Only

Use Material 3 components and patterns.

Do not mix Material 2 (`androidx.compose.material.*`) unless explicitly
requested.

Prefer default Material behavior over custom-painted UI.

---

## Architecture Expectations

Agents should prefer:

* Stateless composables
* Small composable functions
* `@Composable` functions that accept state + event lambdas
* Clear UI trees
* ViewModel + StateFlow separation
* Typed navigation routes

Avoid massive composables.

If a composable exceeds ~150 lines, split it.

---

## Theming Decision Rule

If a color, text style, or shape is needed:

Search the `MaterialTheme` tokens first.

If a suitable role exists, use it.

Do not create new visual tokens inside composables.

---

## Elevation Philosophy

Use `surface` colors instead of fake elevation.

Do NOT simulate depth using opacity or random grays.

Material elevation exists for a reason.

---

## Accessibility

Agents must prioritize:

* strong contrast
* readable text
* clear interaction states
* semantic labels (`contentDescription`)

When uncertain, prefer higher contrast.

---

## Anti-Patterns (DO NOT DO)

Hardcoded colors
Multiple competing accent colors
Custom shadows
Overly decorative UI
Mixing design languages
Theme bypassing

---

## Design Authority

The design system is the single source of truth:

`/docs/ai/design-system.md`

If a UI choice is unclear:

Use the design system. Do not improvise.

---

## Architecture Authority

The architecture guide is the single source of truth:

`/docs/ai/architecture.md`

If an architecture choice is unclear:

Use the architecture guide. Do not improvise.

---

## Compose Authority

The Compose guide is the single source of truth:

`/docs/ai/compose.md`

If a Compose implementation choice is unclear:

Use the Compose guide. Do not improvise.

---

## Animation Authority

The animation guide is the single source of truth:

`/docs/ai/compose-animations.md`

If an animation choice is unclear:

Use the animation guide. Do not improvise.

---

## Testing Authority

The testing guide is the single source of truth:

`/docs/ai/compose-testing.md`

If a testing choice is unclear:

Use the testing guide. Do not improvise.

---

## Localization Authority

The localization guide is the single source of truth:

`/docs/ai/compose-localization.md`

If a localization choice is unclear:

Use the localization guide. Do not improvise.

## Mandatory instruction completion

Treat every applicable instruction in this file as required. Before ending a task, review this file and complete every applicable requirement. When this file specifies an XERJ refresh or BuildShare enqueue, run its exact command whenever the stated condition is met, then follow the stated reporting and stop rules.
