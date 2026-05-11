# Architecture notes

Quick reference for what's where and why. If you only read one doc beyond the README, this is the one.

## Data flow

```mermaid
flowchart LR
    UI["Fragment<br/>(view only)"]
    VM["ViewModel<br/>(state + business logic)"]
    R["Repository<br/>(single source of truth)"]
    DAO["DAO<br/>(@Query, @Insert, ...)"]
    DB[("Room SQLite")]

    UI -- "user intent<br/>(clicks, text)" --> VM
    VM -- "suspend call" --> R
    R -- "suspend call" --> DAO
    DAO -- "SQL" --> DB
    DB -- "Flow<List<Entry>>" --> DAO
    DAO -- "Flow" --> R
    R -- "Flow" --> VM
    VM -- "StateFlow<UiState>" --> UI
```

Reads flow right-to-left (Room → UI, automatically). Writes flow left-to-right (UI → Room, on demand). No layer skips its neighbour.

## Module map

| Package | Responsibility |
|---|---|
| `data/` | Room database (`DiaryDatabase`), DAO (`DiaryEntryDao`), Repository, manual DI container, prefs wrapper, one-shot migration. The only package that knows SQL exists. |
| `viewmodels/` | One per fragment + a shared `DiaryViewModelFactory`. Owns drafts (`StateFlow`), exposes filtered/derived lists via `combine()`. |
| `fragments/` | View layer. `repeatOnLifecycle(STARTED)` to collect flows. No business logic. |
| `adapters/` | `ListAdapter` + `DiffUtil` for entries (with header items) and heatmap cells. |
| `models/` | Plain Kotlin data classes — `DiaryEntry`, `Mood`. Annotated for Room. |
| `security/` | `BiometricGate` — a thin wrapper around `BiometricPrompt` that handles the "no enrolment" edge case. |
| `workers/` | `DailyReminderWorker` — `PeriodicWorkRequest`, schedule/cancel helpers in the companion. |

## Design decisions worth defending

### Why Room (and not just keep SharedPreferences + Gson)

The original code stored a JSON-serialised `List<DiaryEntry>` in a single SharedPreferences key. Three problems with that:

1. Every read deserialised the entire history. Slow at any meaningful scale.
2. No way to query — filtering by mood meant loading everything and filtering in memory.
3. No reactivity. The UI had to re-read after every write.

Room fixes all three: indexed queries, partial reads, and `Flow<List<>>` return types that emit on every relevant change. The migration runs once on first launch via `DiaryStorageMigration` and clears the old prefs.

### Why manual DI instead of Hilt

Hilt pays for itself when you have many feature modules and a multi-screen graph. This app has ~10 classes that need wiring. `AppContainer` is a singleton with three lazy properties (database, repository, prefs) and a `repository(Context)` accessor. Trade-off: I lose constructor-injection ergonomics and compile-time safety. I gain ~15s of build time per change and zero ceremony.

If this project grew a feature module, Hilt would be the right move.

### Why no ViewPager2

The original used a `TabLayout` + `ViewPager2`. Switching to `BottomNavigationView` + a `FrameLayout` with manual `show`/`hide` had two motivations:

- Modern Android conventions favour bottom nav for top-level destinations.
- ViewPager2 keeps adjacent fragments alive eagerly, which made the heatmap (with its big grid bind) feel laggy on tab swipes. Show/hide caches the view but doesn't pre-build off-screen tabs.

`MainActivity.switchTo()` either reuses the cached fragment from `findFragmentByTag` or creates one fresh, then hides the previous.

### Why `selected_date` is still SharedPreferences

The date the user picked on the Write tab is a transient piece of UI state — it's not part of the entry until they hit Save. It survives process death because SharedPreferences is the simplest persistent key-value store for a single string. DataStore would work too; it's a known-trivial migration if it ever becomes inconvenient.

### Why the migration explicitly constructs new entries instead of `copy()`

Gson populates Kotlin objects by reflection. That means it bypasses the constructor and silently leaves non-null defaults as null. The old JSON didn't have a `tags` field, so `entry.tags` came back as `null` despite the type being `List<String>` with `= emptyList()` as a default. Calling `.copy(id = 0)` then propagated the null and crashed the DAO insert.

The fix in `DiaryStorageMigration` is to build a fresh `DiaryEntry(...)` and supply safe defaults for anything that might be missing. Always treat reflection-populated data as potentially malformed at the boundary.

### Why a custom `forgivingClick()` in the Espresso test

The default `ViewActions.click()` requires the target view to be ≥90% visible. When the soft keyboard is up after typing in the entry field, the Save button drops just below that threshold on some devices, and the click action errors out. `forgivingClick()` is a custom `ViewAction` that calls `view.performClick()` directly — bypasses the visibility heuristic but still goes through the real click handler. The test is verifying business logic ("Save persists the entry"), not gesture mechanics, so this is the right level of fidelity.

## How adding a new feature looks

Worked example: adding "favourites only" as a filter.

1. **DAO** — add a `WHERE isFavorite = 1` query, or pass `isFavorite` as a parameter to the existing query.
2. **Repository** — add a method that returns the new flow.
3. **ViewModel** — add a `MutableStateFlow<Boolean>` for the toggle; include it in the existing `combine()`.
4. **Fragment** — bind the toggle to a Material chip, call `viewModel.setFavoritesOnly(...)`.
5. **Test** — add a ViewModel unit test asserting that toggling the flag changes the emitted list.

Five small files, no layer skipped. That's the win.
