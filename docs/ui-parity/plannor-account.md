# Plannor account and keyboard
## Design
A third Plannor tab makes the integration immediately discoverable and leaves Home and Stopwatch intact for personal users. Android keeps the previous Settings entry and a separate account-tab back stack; iOS retains a Settings shortcut to the dedicated tab. No session, sync, server request, storage or project logic changes are intended.
The shared sign-in form includes a password visibility control, Next/Done IME actions, a disabled/loading state, error notice and an explicit privacy note. It scrolls within a width-constrained content area. Existing connected-state actions remain.
## iPhone keyboard
SwiftUI previously respected the keyboard safe area while the shared Settings scaffold independently used imePadding. Compose also defaults to panning its view to keep the focused field above the keyboard (see JetBrains compose-multiplatform issues #4016 and #4902). This is a source-backed likely cause, not a device reproduction. SwiftUI now leaves keyboard resizing to Compose; Compose controller does not pan the root; shell applies IME insets and hides the bottom bar while keyboard is shown. Nested screens consume padding. Existing sheets should be checked because the host behavior is global.
## Review
Open [the responsive HTML layout preview](previews/plannor-account.html). These are interactive design simulations, not native screenshots. It contains seven sizes/states (320–568 logical pixels, 100–200% scale, two keyboard states, dark/light, disconnected/error/connected) and a native checklist.
## Verification
- Actual shared navigation state compiled with available Kotlin 1.9.22 standalone compiler and exercised with 22 assertions (four Home routes, tab restoration/reselection and Back).
- XML resources parsed, no duplicate names; synthetic DOM test generated all seven preview cases and eight native checklist items; git diff --check passed.
- Added common navigation, Android navigator, navigation-bar and shared sign-in UI regression tests.
- Full Gradle command attempted: `GRADLE_USER_HOME=/tmp/timnor-gradle bash gradlew :shared:testAndroidHostTest :app:testDebugUnitTest :app:compileDebugKotlin --console=plain`. Required Gradle 9.5.0 distribution download failed (network unreachable); SDK 37 is missing (installed platforms 34–36). No full app compilation or native test was possible. Chromium binary is absent in cloud. Xcode/iOS runtime unavailable on Linux. Do not ship before native checks, especially keyboard dismiss, scrolling through 200% font, and Home editor sheets.
