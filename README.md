# DiaryApp

A small Android diary app — write a daily entry with a mood, a few tags, and an optional photo, then browse, search, and pin the ones you want to keep close. A calendar heatmap shows your writing streak at a glance, and biometric lock keeps it all behind your fingerprint.

[![Android CI](https://github.com/JoelNirmal/DiaryApp/actions/workflows/android-ci.yml/badge.svg)](https://github.com/JoelNirmal/DiaryApp/actions/workflows/android-ci.yml)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white)
![Min SDK 24](https://img.shields.io/badge/minSdk-24-3DDC84?logo=android&logoColor=white)
![Material 3](https://img.shields.io/badge/Material-3-757575?logo=materialdesign&logoColor=white)
![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)

> Originally this was my CSCU9YH submission at the University of Stirling. After it was marked I came back to it as a portfolio piece — pulled the storage layer off SharedPreferences + Gson onto Room, broke a ~370-line god-fragment into MVVM, added unit and instrumented tests, set up CI, and gave the whole thing a Material 3 facelift with biometric lock, daily reminders, and a tablet layout.

<p align="center">
  <img src="docs/screenshots/write.png" width="240" alt="Write tab"/>
  <img src="docs/screenshots/browse.png" width="240" alt="Browse tab"/>
  <img src="docs/screenshots/heatmap.png" width="240" alt="Stats heatmap"/>
</p>

---

## What it does

- **Write** — pick a date, tap a mood chip, add tags, attach a photo from the gallery, type the entry. Drafts survive rotation and process death.
- **Browse** — every entry grouped by date with sticky headers. Search by date or keyword, filter by mood or tag chip, pin favourites with the ⋮ menu on each card. Edit or delete from the same menu.
- **Stats** — GitHub-style calendar heatmap of the last year of writing, plus your current streak and total entry count.
- **Biometric lock** — optional fingerprint or device-PIN gate on launch via `androidx.biometric`. Toggle it from the toolbar overflow menu.
- **Daily reminder** — a "you haven't written today" notification at 8 PM via WorkManager. Survives reboot and Doze.
- **Material You** — dynamic colour on Android 12+, edge-to-edge, dark mode, splash screen.
- **Tablet layout** — on screens ≥ 600dp the bottom nav becomes a left-side navigation rail and content margins widen so text stays at a readable line length.

---

## Tech stack

| Layer | Choice | Why this and not something else |
|---|---|---|
| Language | Kotlin 2.0 | Default for Android. Coroutines + Flow are the idiomatic async story. |
| UI | XML + Material 3 | Compose would have been a full rewrite of the original assignment. The views are well isolated and Material 3 gives us dynamic colour for free. |
| Architecture | MVVM | `Fragment → ViewModel → Repository → DAO → Room`. One direction of data flow, easy to test the middle. |
| Persistence | Room 2.6 | Migrated off the original SharedPreferences + Gson blob. Compile-time SQL checks and `Flow<List<>>` returns so the UI reacts to writes for free. |
| Async | Coroutines + Flow | `StateFlow` for UI state, `combine` for derived lists. |
| Background work | WorkManager 2.9 | The right tool for "fire a notification at 8 PM every day even after the phone reboots". |
| Image loading | Coil 2.7 | Lighter than Glide and the Kotlin API is nicer. |
| DI | Manual `AppContainer` singleton | Hilt would be overkill for a project this small. The container is ~20 lines and does its job. |
| Tests | JUnit, MockK, Turbine, Espresso | **21 unit tests** for ViewModel logic, **6 instrumented tests** for the DAO and a save-flow smoke. |
| CI | GitHub Actions | Lint + unit tests + `assembleDebug` on every push and PR to `main`. |

---

## Architecture at a glance

```
┌────────────┐   StateFlow    ┌──────────────┐   suspend    ┌──────────────┐   Flow<List>    ┌──────────┐
│  Fragment  │ ◄───────────── │  ViewModel   │ ◄─────────── │  Repository  │ ◄────────────── │   DAO    │
│            │                │              │              │              │                 │  (Room)  │
│ (view only)│ ─── intent ──► │ (UI state +  │ ── call ───► │ (single src  │ ─── query ────► │          │
└────────────┘                │  business)   │              │  of truth)   │                 └──────────┘
                              └──────────────┘              └──────────────┘
```

Fragments only **observe** state and **emit** intents — they don't hold business logic. ViewModels keep drafts and derived state in `StateFlow`s, and use `combine` to fuse the entries flow with the active search/mood/tag filters into a single `entries: StateFlow<List<DiaryEntry>>`. The Repository is a thin pass-through today, but it's the seam where remote sync would slot in later. Room is the only thing that writes; everything reactive downstream comes from its `Flow` queries.

More detail (including the Gson → Room migration story and a few decisions worth defending) in [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

---

## Things I'm proud of

**The Room migration is non-destructive.** Users with entries already saved in the old SharedPreferences + Gson blob don't lose them. On first launch with the new schema, `DiaryStorageMigration` reads the legacy JSON, hands each record to the DAO, and clears the old key. I hit a sharp edge here: Gson populates fields by reflection and silently skips Kotlin's non-null defaults, so a missing `tags` field deserialised to `null` despite the type being `List<String> = emptyList()`. The fix was to build a fresh `DiaryEntry(...)` per record instead of `.copy(id = 0)` — always treat reflection-populated data as suspect at the boundary.

**The big fragment got broken up.** `ViewEntriesFragment` started at 371 lines doing parsing, filtering, rendering, dialogs, and persistence in one place. It's now around 140 lines and only touches the view. `ViewEntriesViewModel` owns the state and the filter logic, `DiaryEntryAdapter` handles the RecyclerView with `DiffUtil`. Much easier to read, much easier to test.

**The heatmap is honest — no charting library.** It's a 7×52 RecyclerView grid, one cell per day, coloured by entries-that-day count. About 200 lines, mostly date math.

**Tests aren't decorative.** ViewModel filter logic is covered with Turbine and a `MainDispatcherRule` so flows can be tested deterministically. The DAO has instrumented tests against an in-memory Room database. There's an Espresso smoke test that types into the entry field and presses Save — I had to write a custom `forgivingClick()` `ViewAction` because the default `click()` rejects targets below 90% visibility, and the Save button drops below that threshold when the soft keyboard is up.

**CI runs on every push.** Lint, unit tests, and `assembleDebug` on push and PR to `main`. No green check, no merge.

---

## What's not done yet

Being upfront about gaps:

- **Export.** No way to back up entries to a file yet. WorkManager + share-intent would handle it.
- **Search highlighting.** Search filters the list but doesn't highlight the matched terms in the body.
- **Cloud sync.** The Repository is set up to take a remote source, but there's no backend behind it.
- **Compose migration.** Would be a meaningful chunk of work; the XML layouts aren't blocking anything today.
- **Full TalkBack pass.** Most views have content descriptions but I haven't sat with the screen reader on through every flow.

---

## Running it locally

You need Android Studio (Hedgehog or newer) and a device or emulator on **API 24+**.

### Clone
```
git clone https://github.com/JoelNirmal/DiaryApp.git
cd DiaryApp
```

### Build and install on a connected device

**Windows (PowerShell or CMD):**
```
.\gradlew installDebug
```

**macOS / Linux / Git Bash on Windows:**
```
./gradlew installDebug
```

Or open the project in Android Studio and press Run — the wrapper takes care of the Gradle version automatically.

### Launch without rebuilding
If the app is already installed:
```
adb shell am start -n android.cs.stir.ac.uk.diaryapp/.MainActivity
```

### Tests

**Windows:**
```
.\gradlew testDebugUnitTest          # 21 unit tests
.\gradlew connectedDebugAndroidTest  # 6 instrumented tests (needs a device)
.\gradlew lint                       # static analysis
```

**macOS / Linux:**
```
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
./gradlew lint
```

The same three commands run in CI on every push.

### Trying the tablet layout without owning a tablet

Force your connected phone to report a tablet width and density, then relaunch:
```
adb shell wm size 1600x2560
adb shell wm density 280
adb shell am force-stop android.cs.stir.ac.uk.diaryapp
adb shell am start -n android.cs.stir.ac.uk.diaryapp/.MainActivity
```

You'll see the bottom nav move to a left-side rail and the content margins widen. Reset when you're done:
```
adb shell wm size reset
adb shell wm density reset
```

---

## Project layout

```
app/src/main/java/android/cs/stir/ac/uk/diaryapp/
├── MainActivity.kt              ← Bottom-nav / rail host, biometric gate, reminder scheduling
├── DiaryApp.kt                  ← Application class — DI container init + one-shot migration
├── adapters/
│   ├── DiaryEntryAdapter.kt     ← Entries RecyclerView (with date headers + DiffUtil)
│   └── HeatmapAdapter.kt        ← 7×52 calendar grid
├── data/
│   ├── AppContainer.kt          ← Manual DI — Room db, repository, prefs
│   ├── AppPreferences.kt        ← Wrapper around SharedPreferences for app-wide flags
│   ├── Converters.kt            ← Room TypeConverters (Mood enum, List<String>)
│   ├── DiaryDatabase.kt         ← Room @Database
│   ├── DiaryEntryDao.kt         ← Queries returning Flow
│   ├── DiaryRepository.kt       ← Single source of truth
│   └── DiaryStorageMigration.kt ← Gson-prefs → Room, runs once on upgrade
├── fragments/
│   ├── EntryInputFragment.kt    ← Write tab
│   ├── ViewEntriesFragment.kt   ← Browse tab
│   └── HeatmapFragment.kt       ← Stats tab
├── models/
│   ├── DiaryEntry.kt            ← @Entity data class
│   └── Mood.kt                  ← Enum with emoji + label
├── security/
│   └── BiometricGate.kt         ← BiometricPrompt wrapper
├── viewmodels/
│   ├── DiaryViewModelFactory.kt
│   ├── EntryInputViewModel.kt
│   ├── ViewEntriesViewModel.kt
│   └── HeatmapViewModel.kt
└── workers/
    └── DailyReminderWorker.kt   ← PeriodicWorkRequest for the 8 PM reminder
```

Tablet-specific resources live in `app/src/main/res/layout-sw600dp/` and `res/values-sw600dp/`.

---

## License

MIT — see [LICENSE](LICENSE).

## Acknowledgements

Built originally for **CSCU9YH (User-Facing Mobile Apps)** at the University of Stirling, then carried forward as a portfolio project.
