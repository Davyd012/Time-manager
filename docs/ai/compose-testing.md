---
name: compose-testing
description: Comprehensive testing guidance for Jetpack Compose apps covering unit, instrumentation, and Compose UI tests.
---

# Compose Testing

## Overview

Compose testing falls into three categories:

* Unit tests - test ViewModels and pure Kotlin logic
* Instrumented tests - run on device/emulator for Android components
* Compose UI tests - verify composables, interaction, and navigation

A well-tested app has many unit tests, some Compose UI tests, and a small
set of end-to-end flows.

---

## Test Types and Locations

* Unit tests: `app/src/test/java/...`
* Instrumented tests: `app/src/androidTest/java/...`
* Compose UI tests: `app/src/androidTest/java/...`

---

## Unit Tests (ViewModel and Logic)

* Use `kotlinx.coroutines.test.runTest` for coroutine code.
* Replace repositories with fakes.
* Test state transitions with `StateFlow`.

Example:

```kotlin
@Test
fun loadsData() = runTest {
    val repo = FakeRoomRepository()
    val vm = RoomViewModel(repo)

    vm.loadData()

    assertThat(vm.state.value.isLoading).isFalse()
}
```

---

## Compose UI Tests

* Use `createAndroidComposeRule<ComponentActivity>()`.
* Set content with the same theme used in the app.
* Interact via semantics and text.

Example:

```kotlin
@get:Rule
val composeRule = createAndroidComposeRule<ComponentActivity>()

@Test
fun showsTitle() {
    composeRule.setContent {
        SmartHomeTheme { TitleScreen() }
    }

    composeRule.onNodeWithText("Title").assertIsDisplayed()
}
```

---

## Instrumented Tests

* Use when testing Android framework integration.
* Avoid real network and database calls; prefer fakes.

---

## Testing Best Practices

1. Keep tests independent and deterministic
2. Prefer fakes over mocks for repositories
3. Avoid real IO in unit tests
4. Test ViewModels without Compose where possible
5. Use Arrange-Act-Assert structure

---

## Running Tests

```bash
./gradlew test
./gradlew connectedAndroidTest
```
