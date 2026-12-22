# design-system.md

## Philosophy

The UI should feel:

* modern
* calm
* warm
* highly readable
* quietly premium

Favor tonal hierarchy over heavy saturation.

Clarity beats decoration.

---

# Color System (Material 3)

All colors come from `MaterialTheme.colorScheme`:

```kotlin
MaterialTheme.colorScheme
```

Never hardcode colors.

---

## Primary

The highest-emphasis color.

Used for:

* Main CTA buttons
* Active navigation items
* Selected controls
* Progress indicators

There should rarely be multiple primary elements on one screen.

---

## On Primary

Used for text/icons on primary surfaces.

Must maintain strong contrast.

Prefer very light tones (typically white).

---

## Primary Container

A softer tonal version of primary.

Used for:

* Chips
* Filter tags
* Search bars
* Icon backgrounds
* Selected states
* Subtle highlights

This color creates structure without demanding attention.

---

## On Primary Container

Used for content on container backgrounds.

Prefer darker tonal values instead of pure black.

---

## Secondary

A supportive accent color.

Used sparingly for:

* Secondary buttons
* Focus states
* Accent highlights
* Less prominent actions

Never compete with primary.

---

## Surface

The default color for elevated UI.

Use for:

* Cards
* Bottom sheets
* Dialogs
* Navigation bars
* Menus

Surface should visually lift from the background.

Avoid tinted cards unless the design explicitly requires it.

---

## Background

Reserved for large app areas.

Typically applied to `Scaffold` or top-level containers.

Should gently contrast with surface to improve depth perception.

Avoid pure white backgrounds.

---

## On Surface

Default text + icon color.

Use dark gray rather than pure black to reduce eye strain.

Applies to:

* Titles
* Body text
* List items
* Standard icons

---

## Outline / Outline Variant

Used for structure without visual noise.

Examples:

* Dividers
* Card borders
* Input borders

Never use primary for borders.

---

## Error

Reserved strictly for:

* Validation
* Destructive actions
* Critical messaging

Never repurpose as a decorative color.

---

# Hierarchy Rule (Very Important)

Visual priority must follow:

Primary -> Primary Container -> Surface

Not:

* Primary everywhere
* Colored cards
* Multiple accents

When everything is loud, nothing is important.

---

# Component Guidelines

## Buttons

* Primary action -> `FilledButton`
* Secondary -> `OutlinedButton`
* Avoid heavily customized buttons

---

## Cards

Must use `surface` colors.

Do not invent background colors.

Let elevation create separation.

---

## Chips

Use:

```kotlin
MaterialTheme.colorScheme.primaryContainer
```

Selected chips should NOT use primary directly.

---

## Text

Always use:

```kotlin
MaterialTheme.typography
```

Extending is allowed. Reinventing is not.

---

# Spacing and Density

Prefer an 8dp spacing rhythm:

* 8 -> tight spacing
* 16 -> standard
* 24 -> comfortable
* 32+ -> section separation

Avoid random values like 13 or 27.

Consistency creates perceived quality.

---

# Radius

Keep corners consistent across the app.

Use `MaterialTheme.shapes`:

* small
* medium
* large

Avoid ad hoc `RoundedCornerShape` values.

---

# Senior UI Rule

If a component feels visually heavy:

Reduce color before reducing size.

Most UI problems are color problems, not layout problems.

---

# Golden Rule

If uncertain:

Use the theme.
Respect hierarchy.
Prefer simplicity.
