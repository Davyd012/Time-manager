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

## Review 02: quieter account
[Refined preview](previews/plannor-account-refined.html) contains nine illustrative panels, including first sign-in, keyboard/error, 200% type, connected Android, and connected iOS. The shared sign-in has a compact icon/title, short optional-use hint, and an expandable privacy row. The shared profile card shows account identity and selected active project count. The iOS sync display remains based on actual state; refresh is an accessible icon action; project linking/addition remain independently accessible. Android retains existing separate project and time screens and its disconnect confirmation. ViewModels/API and sync behavior are unchanged.

Added a native instrumentation test for initially collapsed/expandable privacy details and retained the submit test using the stable action tag. Source resource checks passed (11 translated sign-in/profile/disclosure strings, no duplicate names, three vector files parsed). The preview script generated nine panels and eight checklist items using a synthetic DOM. These are not device screenshots. Full native compilation and testing remain blocked by the previously recorded environment restrictions.

## Review 03: approved smart chips
[Smart-chip focused preview](previews/plannor-smart-chips.html) illustrates six responsive states, including dark/light, 320 dp, 150–200% text, long linked names and busy controls. Implemented common `PlannorProjectActions` for the iOS account project cards and Android projects screen. The green treatment reports a local link only. Edit still opens the existing link menu/sheet. Add and link are distinct, use the same callbacks, and wrap using FlowRow. Android keeps its separate draft/save behavior, and offers direct Add only for an available, non-archived saved selected project that is still selected in the draft. Existing details-sheet functions remain.
Added three instrumentation cases for linked/no-add, 200% font wrapping and independent callbacks, and disabled/unselected link. Updated the Android project row selection-vs-details test. Shared resource validation, six-panel mock generation and git diff --check passed. Gradle 9.5.0 download again failed with network unreachable; native compile and instrumentation remain unverified.

### Contextual spotlight guidance
- Shared host uses measured, fully visible targets; the surrounding UI is dimmed and the highlighted control remains in place.
- Sign-in, first unlinked project, and confirmed project time write are independent one-time hints. Android preferences / iOS user defaults retain dismissal across launches. Help reopens the registered hint without resetting completion.
- Dialog prefers above, flips below, constrains its scrollable height, or uses safe-area centered fallback. Keyboard takes precedence; no auth/project action is triggered by tapping the scrim or spotlight.
- Confirmed project-time metadata is emitted only by successful create-and-allocate / allocate-existing / allocation update responses, not empty refreshes, failures, private entry updates or deletes. The guidance adds no API calls.
- Verification: standalone Compose overlay compiled with cached Compose Android 1.7.5 / Material3 1.3.1 (compile-only resource stubs); 7,960 placement cases passed using actual Kotlin. Normal Gradle 9.5 download failed with network unreachable. Native builds, UI test execution, live sync, and accessibility/device verification are pending.

## Review 06: AGENTS.md alignment (2026-12-22)
Base: `feature/timnor-migration` at `51d31221809a4c5dd9871f3708745c107bd58ef6`. All five earlier commits replayed on this base, which contains the complete instructions commit. Guidelines consulted: AGENTS.md, CAVEMAN.md, design-system, architecture, Compose, smaller composables, animations, testing, localization, system bars, migration platform builds and workers (no new scheduled work).

| Earlier change | Alignment and regression checks |
| --- | --- |
| Account tab and keyboard | Retained typed Android routes and separate stack; extracted Android bottom navigation and shared account tab; theme-based nav dimensions and colors; consumed nested insets. No new backend requests. |
| Sign-in and connected identity | Theme-based icon/touch/form-width metrics; default Material disabled colors; both languages; private use remains optional. Connected shared iOS account uses a keyed lazy list for projects/review rows. |
| Project actions | Direct Material tertiary-container/on-tertiary-container pair for linked status (no custom color mixing); independent Add/Link/Edit, wrapping at large font; new project creation requires selected, available, non-archived, unlinked project. |
| Spotlight | Split host, placement, renderer and card. Shape comes from MaterialTheme; scrim from colorScheme.scrim; highlight outline uses outline role. Named theme metrics, bounded safe area and arrow geometry. Preserved one-time dismissal, help reopening, and no navigation or submission from background tap. |
| Drafts and deletion | Confirm dirty exits, direct clean exits; use latest dismissal callback; save project text selection through recreation; destructive confirmations use error role. Failed work deletion leaves the editor and unsaved draft intact instead of silently closing; shared disconnect now has one consistent confirmation. |
| Sync | Explicit presentation phase, including busy before any result; only confirmed project-time writes can trigger the success hint, not empty checks, conflicts or pending writes. No retry or request added by presentation. |

The shared module uses its existing Compose-runtime StateFlow collector where lifecycle-runtime-compose isn't configured; Android retains collectAsStateWithLifecycle. Existing migration architecture and API contracts are preserved outside the changed scope. The UI review does not establish production sign-in, iOS keyboard behavior, or real-device rendering.

[Guideline-aligned mockups](previews/timnor-guidelines-review.html) illustrate the resulting token treatment, long/large text, confirmation, and spotlight. They intentionally are not native screenshots; prior HTML files show earlier design stages.

Verification:
- Standalone Kotlin/JVM: 10,601 assertions for actual draft-key, account sync/project eligibility, spotlight placement and shared navigation functions, with model definitions extracted unchanged from production source.
- Cached Kotlin 2.0.20/Compose Android 1.7.5/Material3 1.3.1: partial source compilation of shared account, navigation bar, theme, spotlight and draft guard with compile-only resource/model dependencies. Does not validate the configured Kotlin 2.4.21/Compose 1.12.2 target.
- Eight text/foreground color contrast checks across both themes meet 4.5:1; locale additions match and have no duplicate keys.
- Added common unit tests and instrumentation cases for unavailable Add, synchronization loading, disconnect confirmation and work deletion preserving the draft after failure. Target instrumentation not executed.
- Attempted documented Android acceptance command: `bash gradlew :shared:compileAndroidMain :shared:testAndroidHostTest :app:testDebugUnitTest :app:assembleDebug :app:compileDebugAndroidTestKotlin`. Gradle 9.5.0 distribution download failed with network unreachable before compilation; no debug APK produced. BuildShare not enqueued (AGENTS.md requires successful debug build first). Xcode and real-device QA unavailable. Do not treat this audit as release acceptance.
