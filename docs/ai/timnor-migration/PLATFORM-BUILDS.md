# Timnor build environments

This guide describes the current source layout and the checks available for each host. It records build instructions only; passing a build is not release acceptance.

## Modules and identifiers

- `:app` is the Android application. Its namespace and release application ID are `no.timnor.app`; the debug application ID is `no.timnor.app.debug`.
- `:shared` is a Kotlin Multiplatform library with `commonMain`, `androidMain`, `iosArm64Main`, and `iosSimulatorArm64Main` targets. It contains shared date/domain logic, Compose Home/Stopwatch/Month View/Settings screens, Home and Settings ViewModels, persistence and stopwatch contracts, backup validation/encoding, and XLSX generation.
- `iosApp/Timnor.xcodeproj` is the iOS SwiftUI host. It embeds a static `TimnorShared` framework and hosts the common Compose root and feature screens. SwiftUI provides native document import/export and share UI through the shared Settings effect bridge; the legacy toolbar menu remains during migration. The iOS bundle identifier is `no.timnor.ios`.
- Android Room remains `work.db`, schema version 1. The iOS host stores its own JSON file in the app Documents directory; it does not import Android SQLite directly. A shared version-1 backup codec and iOS import/export methods provide a source-level JSON interchange path, which remains uncompiled and unverified.
- Notifications are not implemented on iOS. The stopwatch persists elapsed/start state but does not promise continuous background execution. Android retains its typed Navigation3 host and platform service while rendering common Compose feature screens. Common screen visuals, iOS lifecycle behavior, native document flows, and platform parity remain unaccepted pending target builds and user device checks.

## Windows: Android checks (Command Prompt)

Run from the repository root in Windows Command Prompt:

```cmd
gradlew.bat :shared:compileAndroidMain :shared:testAndroidHostTest :app:testDebugUnitTest :app:assembleDebug :app:compileDebugAndroidTestKotlin
```

These tasks compile shared Android code, run common host tests and app unit tests, assemble the debug APK, and compile Android instrumentation-test sources. They do not execute instrumentation tests or verify a device flow. Device acceptance requires an attached Android device/emulator and representative old-version data as listed in `HANDOFF.md`.

Windows can compile the configured Kotlin/Native iOS framework targets, but cannot run Xcode or iOS simulator tests. Do not treat Android success or Kotlin/Native compilation as iOS app acceptance.

## macOS: iOS build and simulator acceptance

Use a Mac with the Xcode version required by the current Kotlin Multiplatform compatibility decision (currently Xcode 26.4), plus the Apple command-line tools and an iOS simulator runtime. Open `iosApp/Timnor.xcodeproj` in Xcode, select the shared `Timnor` scheme, choose an iOS simulator, then use **Product → Build** and **Product → Run**. The Xcode build phase invokes the checked-in Gradle wrapper through Bash and embeds/signs the static framework for the selected configuration.

On that Mac, also run the shared iOS arm64 and simulator arm64 Kotlin compilation tasks using the repository's Gradle wrapper from a terminal. Run the common tests and Xcode build, then exercise project create/list, persistence across app relaunch, accessibility, and light/dark appearance in the simulator. Record the exact Xcode/Kotlin versions and outcomes in `HANDOFF.md`.

Exercise manual work entries, calendar, stopwatch lifecycle behavior, backup/restore interchange, document selection, sharing, and spreadsheet export. Decide and document the iOS notification behavior or explicitly accept the platform difference. The current source includes an app icon asset, but its visual suitability has not been reviewed. The host has no production signing configuration and is not release-ready.

## Data and release acceptance

Android data transfer uses the documented version-1 JSON backup and restore flow because the changed application ID installs separately. Keep the existing old installation and a representative backup until the restored projects and work entries are checked on a device. The iOS JSON persistence file is a separate internal store. A common version-1 codec and iOS store import/export methods plus native document picker/share UI now exist in source, but end-to-end transfer has not been compiled or verified.

Debug/release Android APK assembly does not establish production signing: both Android build types currently use the debug signing configuration. No signing credentials, publishing configuration, or store submission are included in this migration.
