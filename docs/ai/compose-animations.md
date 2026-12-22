---
name: compose-animations
description: "Practical guide for Jetpack Compose animations with decision rules, simple examples, and performance best practices."
---

# Compose Animations

## Decision Guide

Implicit -> simple state changes (size, color, alpha)
Explicit -> multiple properties or lifecycle control
Visibility -> enter/exit transitions
Content -> swap content with transitions
Infinite -> looping shimmer or pulse (use sparingly)

Prefer the simplest approach that achieves the goal.

---

## Implicit Animation (Preferred)

Use when animation is triggered by state change.

```kotlin
val size by animateDpAsState(
    targetValue = if (expanded) 200.dp else 120.dp,
    animationSpec = tween(durationMillis = 300)
)

Box(modifier = Modifier.size(size))
```

Why: minimal boilerplate, great performance.

---

## Visibility Animation

Use for enter/exit transitions.

```kotlin
AnimatedVisibility(
    visible = isVisible,
    enter = fadeIn() + slideInVertically(),
    exit = fadeOut() + slideOutVertically()
) {
    Content()
}
```

---

## Content Animation

Use when swapping content states.

```kotlin
AnimatedContent(targetState = state) { target ->
    StateContent(target)
}
```

---

## Explicit Animation (More Control)

Use for more complex timing or multiple properties.

```kotlin
val transition = updateTransition(targetState = expanded, label = "expand")
val alpha by transition.animateFloat(label = "alpha") { if (it) 1f else 0.5f }
```

---

## Infinite Animation (Use Sparingly)

```kotlin
val infinite = rememberInfiniteTransition(label = "pulse")
val alpha by infinite.animateFloat(
    initialValue = 0.6f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse)
)
```

---

## Performance Rules

* Prefer implicit animations
* Keep animated content lightweight
* Avoid infinite animations in large lists
* Test on real devices

---

## Anti-Patterns

* Over-animating
* Janky curves or long durations
* Infinite animations everywhere
* Animating layout when a simple alpha would do

---

## Golden Rule

Animation should feel fast, smooth, and purposeful, never distracting.
