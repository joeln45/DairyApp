# Future Work

Features deliberately deferred from the portfolio upgrade — listed so it's
clear they were considered, not overlooked. Roughly priority-ordered.

## Architecture

- **Hilt / Koin DI.** Manual constructor injection through `AppContainer`
  works fine at this scale. Once the dep graph passes ~15 objects, switch.
- **Real Room migrations.** The current build uses
  `fallbackToDestructiveMigration()`, which wipes the table on schema bump.
  Before shipping, write proper `Migration(N, N+1)` instances that preserve
  user data.
- **Jetpack Compose rewrite.** The whole UI layer is candidate for a Compose
  port. Skipped here to keep the diff focused on data-layer modernisation;
  Compose would have been a 2-3 week side-quest.

## Storage & sync

- **SQLCipher / encrypted database.** Diary entries are sensitive; an
  `androidx.security` keyset + SQLCipher would encrypt at rest.
- **Cloud sync** (Firebase / WebDAV / Drive). Multi-device support.
- **Export / import.** Plain-text or JSON export for backup, with re-import
  to a fresh install.

## UX

- **Markdown rendering** in entry view (bold, italics, headings, code).
- **Multiple photos per entry** — schema would need a separate
  `entry_photos` table, foreign-keyed to entries.
- **Voice notes.** Record + transcribe via the on-device speech recogniser.
- **Mood-trend charts.** A line/area chart of mood over the last N weeks.
- **Reminder time picker.** The current build hardcodes 9pm; let the user
  pick.
- **Custom mood values.** Today the `Mood` enum is fixed at six; let users
  add their own.

## Polish

- **Material You dynamic colour** on Android 12+ via `DynamicColors.applyToActivitiesIfAvailable()`.
- **Per-entry edit history** — keep the original timestamps when content
  is edited rather than overwriting in place.
- **Search highlighting** — surface matched substrings in tinted spans.
- **App widget** — quick "today's entry" home-screen widget.
- **Wear OS companion** for one-line on-the-go entries.

## Engineering

- **Instrumented tests in CI** via Gradle Managed Devices or Firebase Test
  Lab. Currently only unit tests run on every push; instrumented tests are
  manual.
- **Code coverage** report via Jacoco, surfaced in PRs.
- **Baseline profiles** to speed up cold start.
- **F-Droid release** — open-source-friendly distribution channel.
