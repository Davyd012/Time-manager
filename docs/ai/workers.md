# workers.md

## Purpose

Define how WorkManager jobs are scheduled and executed in this project.

---

## General Rules

* Prefer `ReadingReminderScheduler` for reminder-related work.
* Use **unique work names** to avoid duplicates.
* Use `Data` keys for trigger types and keep them consistent.
* Work should be idempotent and safe to retry.
* Workers do not touch UI directly.

---

## Reminder Work Patterns

* Periodic schedule:
  - Unique name: `reading_reminder_work`
  - Policy: `ExistingPeriodicWorkPolicy.UPDATE`
* One-time actions (snooze/test):
  - Unique name: `reading_reminder_action_work`
  - Policy: `ExistingWorkPolicy.REPLACE`
* Input data key:
  - `REMINDER_TRIGGER_KEY` with values:
    - `TRIGGER_TYPE_NORMAL`
    - `TRIGGER_TYPE_SNOOZE`
    - `TRIGGER_TYPE_TEST`

---

## Worker Responsibilities

`ReadingReminderWorker` must:

* Load current settings from `ReminderSettingsRepository`.
* Respect `remindersOn`, unless trigger is `test`.
* Check notification permission (`NotificationManagerCompat.areNotificationsEnabled()`).
* Compute due chapters, then show notification via `ReminderNotifications`.
* Update `lastNotificationTimestamp` when a notification is delivered (except test).

---

## Scheduling Rules

* Use `scheduleNext(settings)` after settings change.
* Use `scheduleSnooze(minutes)` for snooze actions.
* Call `cancel()` when reminders are disabled.

---

## Files

* `features/reminders/work/ReadingReminderScheduler.kt`
* `features/reminders/work/ReadingReminderWorker.kt`
