# Hours-entry sheet

Shared Home and Month View editor, Android and iOS:
- Title/date and accessible close icon in a single header. Editing has a distinct title; new entries have optional help.
- Existing project/task selection, add project, period mode, manual pickers and description are retained. Shorter labels: Starttid and Registrer flere dager.
- A primary save action and outlined destructive action use Material 3 theme roles. On narrow/font-scaled layouts the actions and time fields stack without enforcing a fixed text height. Buttons retain at least 56dp minimum height; the form scrolls with keyboard insets.
- Close still uses the draft-exit guard; deletion and cross-storage moves retain confirmation. No persistence or API changes.

## Verification
- Actual header, actions and manual field sources compile against cached Compose Android 1.7.5 / Material3 1.3.1 using resource/date/dialog substitutes. This is a focused compatibility check, not a native project build.
- Five HTML layout variants visually rendered and checked, including 320dp/200% text, light/dark, add/edit/period. HTML approximates Compose only.
- Android regression coverage updated for accessible close, new-entry help, large text, save/delete and period mode. Instrumentation not executed.
- Repository-pinned Gradle 9.5.0 download blocked (network unreachable). Android APK, iOS build, keyboard/safe-area behavior and real device layout remain unverified. BuildShare was not enqueued.
