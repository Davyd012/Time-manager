# Timnor localization parity

Supported UI languages: Norwegian Bokmål (nb), English (en), Russian (ru).
Norwegian remains the default. The explicit nb catalogs mirror the default so
an OS language list containing both Norwegian and English cannot accidentally
select English when Norwegian was chosen. Android advertises these languages in
its locale configuration; the iOS Xcode variant group bundles all three.

## Resource maintenance

- Shared Compose: `shared/src/commonMain/composeResources/values*/strings.xml`.
- Legacy Android: `app/src/main/res/values*/strings.xml`.
- Native iOS: `iosApp/{nb,en,ru}.lproj/Localizable.strings`.
- Edit every translation when adding/changing a displayed string; mirror the
  default Norwegian file into values-nb. Use whole phrases, positional
  placeholders, and Russian one/few/many/other plurals for counts.
- Keep dates within a sentence grammatically distinct from standalone month
  names (e.g. декабрь vs 24 декабря). Decimal separators and duration units
  follow the displayed language, not a hardcoded Norwegian/English format.
- Timnor, Plannor, Excel, and NOK are product/currency identifiers, not translated.
  User-entered content, server-provided project names, API identifiers, and the
  existing Excel workbook/file contract are intentionally unchanged.

Run `python scripts/check_localization.py` before committing. This checks
resource keys, duplicates, placeholder positions/types, arrays, plural forms,
explicit Norwegian parity, shared references, native iOS keys, and locale registration.

## Device regression checklist

On both Android and iOS, select NB, EN, then RU in the OS app language settings
(where supported), relaunch and repeat:

- Home/weekly and monthly calendar: all seven weekdays and month labels,
  including a Russian date within a sentence; hour and pay units; month sharing.
- Manual, period and stopwatch registration, project editing and deletion,
  confirmation dialogs, first-use guidance, error/loading states.
- Plannor sign-in, linked projects, permission errors, relocation confirmation,
  sync pending/review states, import and time allocation.
- Settings, backup create/restore/share, Excel export, native notifications.
- Narrow 320dp/pt and 390dp/pt screens, large system text, light/dark modes,
  switching language with an existing local database; no clipped actions or
  mixed-language fallback. Test dynamic counts 0, 1, 2, 5, 11, 21, 22, 25.
- Verify local user content and sync behavior are unchanged.

Resource validation and isolated Kotlin formatting tests can run without an
emulator; neither establishes native UI rendering or successful full builds.
