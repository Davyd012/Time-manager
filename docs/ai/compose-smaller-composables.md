# Compose Folder Structure - Small Composable Guidance

- Organize by feature, not one global `ui/` or `components/` folder.

```text
app/src/main/java/org/examples/smart_home/
  features/
    room/
      presentation/
        RoomDetailScreen.kt
        components/
          RoomHeader.kt
    devices/
      presentation/
```

- Composables used only in one feature -> keep them inside that feature folder.
- Reusable composables -> `features/commons/` (or a shared `ui/components` folder
  if introduced later).

```text
app/src/main/java/org/examples/smart_home/
  features/
    commons/
      OutlinedButton.kt
      ErrorMessageView.kt
```

- If a composable grows large (~150-200+ lines) -> give it its own file inside
  `components/`.

```text
components/
  header/
    Header.kt
    HeaderTitle.kt
    HeaderActions.kt
```

- Small composables used only in one file -> keep them private in that file
  (`private fun HeaderTitle(...)`).
- Avoid a root structure that is only `screens/` + `components/`.

Recommended baseline:

```text
app/src/main/java/org/examples/smart_home/
  features/
  navigation/
  ui/theme/
  core/
```
