# DiaryApp

An Android diary app written in Kotlin. Users record daily entries with optional photos, search them, pin favourites, and (after the upgrade in progress) view a writing-streak heatmap, get daily reminders, and lock the app behind a fingerprint.

> **Status:** Originally a university coursework submission (CSCU9YH, University of Stirling, December 2025). Currently being refactored into a portfolio-grade project — see [Roadmap](#roadmap) below.

---

## Screenshots

_Coming soon — screenshots will be added in `docs/screenshots/` once Layer 4 features land._

---

## Features

**Currently shipping:**
- Date selection, entry creation, and entry list across three tabs (ViewPager2 + TabLayout)
- Photo attachments via Android Photo Picker
- Search by content, pin/unpin entries, edit, delete
- Local persistence (SharedPreferences + Gson today, Room database after Layer 2)

**In progress (see Roadmap):**
- MVVM architecture with Room + ViewModel + Flow
- Mood and tag support per entry, with filter chips
- Daily reminder notification (WorkManager)
- Biometric lock on app launch
- Calendar heatmap of writing streak
- Unit + instrumented tests
- GitHub Actions CI

---

## Tech stack

| Layer | Technology |
|-------|------------|
| Language | Kotlin 2.0.21 |
| Build | Gradle (Kotlin DSL), AGP 8.13.1 |
| Min / Target SDK | 24 / 36 |
| UI | Android Views (XML), Material Components, ViewPager2 |
| Persistence | SharedPreferences + Gson _(migrating to Room)_ |
| Architecture | Single Activity, multi-Fragment _(migrating to MVVM)_ |

---

## Build and run

### Prerequisites
- JDK 17
- Android SDK with platform 36 installed
- An Android device with USB debugging enabled, or an emulator

### Build
```bash
./gradlew assembleDebug
```

### Install on connected device
```bash
./gradlew installDebug
```

### Run unit tests
```bash
./gradlew testDebugUnitTest
```

---

## Architecture

```
MainActivity (single Activity)
   |
   +-- ViewPager2 + TabLayout
        |
        +-- DatePickerFragment   (pick a date)
        +-- EntryInputFragment   (write content, attach photo)
        +-- ViewEntriesFragment  (list, search, pin, edit, delete)

DiaryStorage   <-- shared data layer; will become DiaryRepository -> Room DAO -> DB
```

After Layer 2, the data flow becomes:

```
Fragment <-- StateFlow -- ViewModel <-- Flow -- Repository <-- Flow -- Room DAO -- SQLite
```

---

## Roadmap

This repo is being upgraded in five layers. Detailed plan in [`dev/project_plan.md`](dev/project_plan.md).

- [x] **Layer 1** - Repo hygiene: relocate, git init, README, LICENSE
- [ ] **Layer 2** - Architecture: view binding, Room, Repository, ViewModels, RecyclerView refactor
- [ ] **Layer 3** - Tests: unit + instrumented
- [ ] **Layer 4** - Features: mood/tags, daily reminder, biometric lock, calendar heatmap
- [ ] **Layer 5** - CI, screenshots, GitHub Actions badge

Future ideas (not planned for this iteration) live in [`FUTURE.md`](FUTURE.md).

---

## Project background

Written for CSCU9YH (Mobile App Development) at the University of Stirling. The original submission met all required criteria plus four advanced features (persistent storage, search, photo attachments, entry management). The portfolio upgrade replaces SharedPreferences with Room, introduces MVVM, adds tests and CI, and layers in features that demonstrate modern Android skills.

## License

[MIT](LICENSE)
