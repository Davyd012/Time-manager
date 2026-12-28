# Timnor contrast checks

Retain the existing warm Material 3 palette. Text on selected/tinted
surfaces uses the matching on-container role, never the surrounding
surface variant. Text on neutral surfaces can use onSurfaceVariant.
Use inherited content color for shared content nested in differently
colored surfaces. Do not independently interpolate foreground and
background between opposite luminance states.

## Regression matrix

- Stopwatch: select linked/unlinked projects; check name, hourly rate,
  Plannor metadata, selected checkmark, sync badge and menu.
- Time editor: select and deselect projects, including linked projects.
- Home/month: verify date, hour count, selected border, today border,
  timeline rows, empty timeline and copy-hours feedback.
- Account: check connected badges, projects, error/review and pending
  states, input labels, buttons and navigation in both themes.
- Test at 320dp, 390dp, tablet and 100%, 150%, 200% system text.
- Normal readable text: target contrast >= 4.5:1; meaningful outline and
  progress track >= 3:1. Do not judge disabled or transient faded content
  as active text. Always verify selected state with a non-color cue.
- Run the shared TimnorColorContrastTest and review native screenshots
  on Android/iOS before release. A palette check alone is not a rendered
  accessibility audit.
