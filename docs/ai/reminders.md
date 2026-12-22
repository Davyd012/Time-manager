# reminders.md

## Purpose

Document the Reading Reminders system so new work stays consistent and safe.

---

## Key Pieces

* `ReminderSettingsRepository` (SharedPreferences-backed)
  - Source of truth for reminder settings.
  - Use `currentSettings()` for a snapshot.
  - Use `settingsFlow` for reactive UI.
  - `enabled` is normalized to `remindersOn` in the repository.
* `ReminderSettings`
  - `remindersOn`, `mode`, `hourOfDay`, `minute`, `daysOfWeek`, `snoozeMinutes`,
    `lastNotificationTimestamp`.
* `ReadingReminderScheduler`
  - Owns reminder scheduling.
  - `scheduleNext(settings)` for the normal schedule.
  - `scheduleSnooze(minutes)` for one-time snooze actions.
  - `scheduleTestReminder()` for immediate test notifications.
  - Normal reminders use `AlarmManager` so selected times can fire while the
    device is idle.
  - Normal reminders use `setAlarmClock()` when exact alarm access is granted.
  - Do not silently fall back to an inexact alarm for normal reminders; that can
    create late notifications on Samsung/Doze-managed devices.
  - Uses unique work names:
    - `reading_reminder_work` (legacy normal work cancellation)
    - `reading_reminder_action_work` (one-off)
* `ReminderAlarmReceiver`
  - Receives scheduled reminder alarms.
  - Reschedules the next reminder.
  - Delivers the reminder directly through `ReadingReminderDelivery` instead of
    handing normal alarms to WorkManager.
* `ReadingReminderDelivery`
  - Shared delivery logic for alarm receiver and worker paths.
  - Checks notification permission and settings before showing.
  - Updates `lastNotificationTimestamp` for normal/snooze, not test.
* `ReadingReminderWorker`
  - Reads `REMINDER_TRIGGER_KEY`:
    - `TRIGGER_TYPE_NORMAL`, `TRIGGER_TYPE_SNOOZE`, `TRIGGER_TYPE_TEST`.
  - Delegates delivery to `ReadingReminderDelivery`.
* `ReminderNotifications`
  - Creates channel and shows notifications.
  - Uses a fixed `NOTIFICATION_ID` so updates and canceling are consistent.
  - Snooze action uses `ReminderActionReceiver`.
* `ReminderActionReceiver`
  - Handles snooze action.
  - Cancels the current notification and schedules snooze.
  - Shows a short confirmation toast.

---

## Snooze Flow (Expected UX)

1. Reminder fires at scheduled time.
2. User taps **Snooze** action.
3. Current notification is dismissed.
4. User gets feedback (toast).
5. A one-time WorkManager job fires after the snooze delay.
6. Snoozed notification shows the same actions.

---

## Do / Do Not

* Do schedule reminders via `ReadingReminderScheduler`.
* Do deliver normal scheduled reminders from `ReminderAlarmReceiver`.
* Do keep snooze actions inside `ReminderActionReceiver`.
* Do cancel the current notification when snoozing.
* Do keep `NOTIFICATION_ID` stable.
* Do require exact alarm access for normal scheduled reminders.
* Do not enqueue WorkManager requests directly from UI.
* Do not route normal scheduled alarms through WorkManager.
* Do not schedule normal reminders with `setAndAllowWhileIdle()` as a fallback.
* Do not show notifications if `remindersOn` is false and trigger is not test.
* Do not bypass `ReminderSettingsRepository` for settings updates.

---

## Files

* `features/reminders/data/ReminderSettings.kt`
* `features/reminders/data/ReminderSettingsRepository.kt`
* `features/reminders/work/ReadingReminderScheduler.kt`
* `features/reminders/work/ReminderAlarmReceiver.kt`
* `features/reminders/work/ReadingReminderDelivery.kt`
* `features/reminders/work/ReadingReminderWorker.kt`
* `features/reminders/work/ReminderActionReceiver.kt`
* `features/reminders/notifications/ReminderNotifications.kt`
