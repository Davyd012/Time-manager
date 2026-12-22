# compose-localization.md

## Purpose

Define how localization is used in this app and how to add new strings
consistently across all supported languages.

---

## Rules

* Do not hardcode user-facing strings in UI.
* Always read strings from resources using `stringResource`.
* Add new strings to `strings.xml` and every localized `values-<locale>` file.
* If a translation is not ready, add a TODO and use English as a fallback.

---

## Where Localization Lives

* `app/src/main/res/values/strings.xml`
* `app/src/main/res/values-<locale>/strings.xml`

---

## Using Strings in UI

Preferred:

```kotlin
Text(stringResource(R.string.loading))
```

For plurals:

```kotlin
Text(pluralStringResource(R.plurals.device_count, count, count))
```

Avoid:

```kotlin
Text("Loading...")
context.getString(R.string.loading)
```

---

## Adding a New String

1. Add a key/value to `values/strings.xml`.
2. Add the translated value to each `values-<locale>/strings.xml`.
3. If translation is unknown, add a TODO and reuse English for now.

Example:

```xml
<!-- values/strings.xml -->
<string name="new_feature_title">New feature</string>

<!-- values-es/strings.xml -->
<!-- TODO(i18n): translate new_feature_title -->
<string name="new_feature_title">New feature</string>
```

---

## Naming Guidance

* Use clear, descriptive keys.
* Keep naming consistent across languages.
* Prefer whole sentences over fragmented strings when possible.
