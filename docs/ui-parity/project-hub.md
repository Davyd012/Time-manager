# Projects and hour-entry shortcuts

Both Android's active Navigation 3 host and the shared iOS shell now show Home, Projects, Timer and Account. The Projects destination is separate from the existing Plannor linking/management route; account selection, nested routes, Home calendar selection and stopwatch data are preserved.

- The Projects list is searchable by local or linked project name and ordered by most recent recorded work, then name. Each row has a labelled clock-plus action and overflow menu with existing edit/delete confirmation; create project remains separate.
- The project shortcut opens the same WorkEntrySheet with that project and today's local date. The Home/Month entry flow keeps its selected calendar date. Starting a draft updates date and project together; no initial lookup of another project's tasks.
- Selected project remains visible above the bounded recent shortcuts. All projects opens a searchable list; at narrow widths or larger font sizes the horizontal row is replaced by the full picker. Long labels wrap in the summary/list. Plannor/link status, rates and sync indicators are displayed using existing tokens and components.
- The form scrolls independently of the save/delete controls. The existing period, duration, task, draft-discard and local/cloud relocation logic remains.
- If a selected project is removed during an edit, project and task selection are cleared. Date, duration and description remain. Both manual and period saves reject a missing project, never default to another. A new explicit selection is required.

## Verification checklist

- [ ] Android and iOS builds and common tests on the native validation runner.
- [ ] Android device: four tabs, account subroutes and back; iOS: four tabs and back gestures.
- [ ] At 320/390/430 dp, light/dark, 100%/150%/200% font, verify no overlap/truncation of action text, navigation and sheet footer; search with keyboard and long project names.
- [ ] Home set to yesterday → select project B's clock-plus: today/B, then return to Home unchanged.
- [ ] Remove B while the editor is open: keep date/time/description, prevent both manual and period saves until explicit reselection.
- [ ] Existing entry edits, cloud moves, locked project deletion, stopwatch and period registration regression.
- [ ] One project, no projects, 50+ projects, duplicate names and linked names unavailable.
- [ ] Do not merge/release until native runtime and existing backend relocation gates are verified.

The HTML preview illustrates implemented layout and states; it is not a native screenshot.
