# DiaryApp - Testing Checklist

Tools used:
- **JUnit 4** - test runner
- **kotlinx-coroutines-test** - test dispatchers, runTest
- **Turbine** - assertions on Flow emissions
- **Mockito-Kotlin** - test doubles where needed (kept minimal; prefer fakes)
- **Room in-memory DB** - DAO tests
- **AndroidX Test + Espresso** - instrumented and UI tests

## Unit tests (app/src/test)

### DiaryRepositoryTest
- [ ] save() inserts entity via the DAO
- [ ] observeAll() emits the latest list when DAO changes
- [ ] toggleFavorite() flips the isFavorite flag and persists
- [ ] delete() removes entity and the resulting Flow no longer contains it
- [ ] migrateFromSharedPrefs() inserts all legacy entries and clears prefs (idempotent)

### EntryInputViewModelTest
- [ ] saveEntry() with empty content emits a validation error (does not call repository)
- [ ] saveEntry() with valid content calls repository.save once
- [ ] photo URI is preserved through save
- [ ] selected date defaults to today when nothing in SharedPreferences
- [ ] mood and tag selections are included in the saved entity

### ViewEntriesViewModelTest
- [ ] entries are sorted with pinned first, then by timestamp desc
- [ ] search filters entries by content substring (case-insensitive)
- [ ] filter by mood narrows the list correctly
- [ ] filter by tag narrows the list correctly
- [ ] clearing search restores the full list

## Instrumented tests (app/src/androidTest)

### DiaryDaoTest (in-memory Room)
- [ ] insert + observeAll round-trip
- [ ] update preserves id and timestamp
- [ ] delete by id removes only that row
- [ ] query by date range returns expected subset
- [ ] query by mood returns only matching entries

### EntryFlowSmokeTest (Espresso)
- [ ] Launch app, swipe to EntryInput, type content, tap Save, swipe to ViewEntries, assert content visible

## Manual QA on phone (before tagging a release)

- [ ] Cold start, app opens to date picker tab
- [ ] Pick a date, switch to entry input, content saves with that date
- [ ] Add a photo, save entry, photo thumbnail appears in list
- [ ] Search bar filters as you type
- [ ] Pin an entry, verify it floats to the top
- [ ] Edit an existing entry, changes persist after restart
- [ ] Delete an entry, gone after restart
- [ ] Rotate the device while editing, draft text persists
- [ ] Enable biometric lock, restart app, prompt appears
- [ ] Enable daily reminder, force run via WorkManager testing API, notification fires
- [ ] Heatmap tab: cells coloured for days with entries, empty days are blank
- [ ] Toggle dark mode at OS level, app theme follows

## Edge cases worth testing explicitly

- [ ] Two entries on the same date with the same timestamp (millisecond collision)
- [ ] Photo URI revoked after entry is saved (gracefully degrades to "no photo")
- [ ] App opened during DST transition day (date arithmetic in heatmap)
- [ ] Very long entry content (10k+ chars) in list and detail
- [ ] Tag list with non-ASCII characters
- [ ] User has no fingerprint enrolled but biometric toggle is on (falls back to device PIN)
