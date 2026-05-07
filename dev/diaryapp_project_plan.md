# DiaryApp - Project Plan

Solo developer, evenings and weekends. Estimates are realistic, not optimistic.

## Phase 1: Repo hygiene (Done - day 1)
- [x] Move project to C:\dev\DiaryApp
- [x] git init, configure .gitignore
- [x] Write README.md, LICENSE
- [x] Generate planning docs

## Phase 2: Architecture migration (5-7 evenings)
- [ ] Enable view binding in app/build.gradle.kts
- [ ] Replace findViewById in MainActivity, all fragments
- [ ] Add Room dependencies, create DiaryEntryEntity, DiaryEntryDao, DiaryDatabase
- [ ] Add TypeConverters for tags list
- [ ] Create DiaryRepository wrapping the DAO, exposing Flow<List<DiaryEntry>>
- [ ] Create EntryInputViewModel, ViewEntriesViewModel
- [ ] Wire fragments to observe ViewModel state via repeatOnLifecycle + Flow
- [ ] One-shot migration: read SharedPrefs entries, insert into Room, mark migrated
- [ ] Refactor ViewEntriesFragment: extract RecyclerView, DiaryEntryAdapter (ListAdapter + DiffUtil), item_diary_entry.xml
- [ ] Delete DiaryStorage.kt
- [ ] Verify on phone: existing entries appear, rotation preserves draft

## Phase 3: Tests (3-4 evenings)
- [ ] Add JUnit, Mockito, kotlinx-coroutines-test, Turbine deps
- [ ] DiaryRepositoryTest (fake DAO)
- [ ] EntryInputViewModelTest (validates save behaviour)
- [ ] ViewEntriesViewModelTest (search and filter logic)
- [ ] Room DAO test (in-memory DB, instrumented)
- [ ] One Espresso smoke test (launch -> type -> save -> see in list)
- [ ] Run on phone via connectedDebugAndroidTest

## Phase 4: Portfolio features (7-10 evenings)
- [ ] Mood + tags: extend Entity, DAO queries, EntryInputFragment UI, filter chips on ViewEntriesFragment
- [ ] Daily reminder: DailyReminderWorker + WorkManager scheduling + notification channel + settings toggle
- [ ] Biometric lock: BiometricGate wrapper, MainActivity gates the UI behind it, settings toggle
- [ ] Calendar heatmap: HeatmapFragment, HeatmapAdapter, HeatmapViewModel computes daily counts, add tab to PageAdapter
- [ ] Verify each feature on phone

## Phase 5: CI and polish (2-3 evenings)
- [ ] Write .github/workflows/android-ci.yml (lint + unit tests)
- [ ] Add CI badge to README
- [ ] Take screenshots on phone, save to docs/screenshots/
- [ ] Embed screenshots in README
- [ ] Write FUTURE.md
- [ ] Manual GitHub repo creation + push (Joel does this)

## Milestones

| Milestone | Target |
|-----------|--------|
| Phase 1 done | Day 1 |
| Phase 2 done | End of week 2 |
| Phase 3 done | End of week 3 |
| Phase 4 done | End of week 5 |
| Phase 5 done, repo public | End of week 6 |

## Risks

- VS Code Kotlin support is weaker than Android Studio. Likely fallback: open Android Studio for emulator/AVD only when needed.
- WorkManager periodic work has minimum 15-minute interval; daily reminder is fine but be aware during testing.
- Biometric API behaviour varies across Android versions (especially fingerprint vs device credential). Test on the actual phone, not just an emulator.
- Photo URIs from the existing SharedPreferences entries may use a content URI scheme that requires re-grant of permission. Migration step must handle this gracefully (drop URI if unreadable, keep entry text).
