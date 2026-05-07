# DiaryApp - Folder Structure

Target layout after all 5 layers complete. Comments mark the purpose of each file.

```
DiaryApp/
├── .github/
│   └── workflows/
│       └── android-ci.yml             # Runs lint + unit tests on push and PR
├── app/
│   ├── build.gradle.kts               # Module-level build: deps, plugins, viewBinding
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml    # Permissions: POST_NOTIFICATIONS, USE_BIOMETRIC
│       │   ├── java/android/cs/stir/ac/uk/diaryapp/
│       │   │   ├── MainActivity.kt              # Hosts ViewPager2, biometric gate
│       │   │   ├── adapters/
│       │   │   │   ├── PageAdapter.kt           # ViewPager FragmentStateAdapter
│       │   │   │   ├── DiaryEntryAdapter.kt     # RecyclerView ListAdapter + DiffUtil
│       │   │   │   └── HeatmapAdapter.kt        # Heatmap grid cell adapter
│       │   │   ├── data/
│       │   │   │   ├── DiaryEntryEntity.kt      # @Entity (Room table)
│       │   │   │   ├── DiaryEntryDao.kt         # @Dao (queries return Flow)
│       │   │   │   ├── DiaryDatabase.kt         # @Database + TypeConverters
│       │   │   │   └── DiaryRepository.kt       # Single source of truth for UI
│       │   │   ├── fragments/
│       │   │   │   ├── DatePickerFragment.kt
│       │   │   │   ├── EntryInputFragment.kt
│       │   │   │   ├── ViewEntriesFragment.kt
│       │   │   │   ├── HeatmapFragment.kt       # Calendar heatmap tab
│       │   │   │   └── SettingsFragment.kt      # Reminder + biometric toggles
│       │   │   ├── models/
│       │   │   │   ├── DiaryEntry.kt            # Domain model (UI-facing)
│       │   │   │   └── Mood.kt                  # Enum: HAPPY, NEUTRAL, SAD, etc.
│       │   │   ├── security/
│       │   │   │   └── BiometricGate.kt         # BiometricPrompt wrapper
│       │   │   ├── viewmodels/
│       │   │   │   ├── EntryInputViewModel.kt
│       │   │   │   ├── ViewEntriesViewModel.kt
│       │   │   │   └── HeatmapViewModel.kt
│       │   │   └── workers/
│       │   │       └── DailyReminderWorker.kt   # WorkManager periodic worker
│       │   └── res/
│       │       ├── layout/
│       │       │   ├── activity_main.xml
│       │       │   ├── fragment_date_picker.xml
│       │       │   ├── fragment_entry_input.xml
│       │       │   ├── fragment_view_entries.xml
│       │       │   ├── fragment_heatmap.xml
│       │       │   ├── fragment_settings.xml
│       │       │   ├── item_diary_entry.xml    # RecyclerView row
│       │       │   └── item_heatmap_cell.xml   # Heatmap cell
│       │       ├── values/
│       │       │   ├── strings.xml
│       │       │   ├── colors.xml
│       │       │   └── themes.xml
│       │       └── xml/
│       ├── test/                                # Unit tests (JVM)
│       │   └── java/android/cs/stir/ac/uk/diaryapp/
│       │       ├── DiaryRepositoryTest.kt
│       │       ├── EntryInputViewModelTest.kt
│       │       └── ViewEntriesViewModelTest.kt
│       └── androidTest/                         # Instrumented tests (device)
│           └── java/android/cs/stir/ac/uk/diaryapp/
│               ├── DiaryDaoTest.kt
│               └── EntryFlowSmokeTest.kt
├── dev/                                         # Internal planning docs (not part of app)
│   ├── diaryapp_readme.md
│   ├── diaryapp_project_plan.md
│   ├── diaryapp_folder_structure.md
│   ├── diaryapp_testing_checklist.md
│   ├── diaryapp_deployment_guide.md
│   └── diaryapp_progress_tracker.md
├── docs/
│   └── screenshots/                             # README assets
├── gradle/
│   ├── libs.versions.toml                       # Version catalog (single source of truth for deps)
│   └── wrapper/
├── .gitignore
├── build.gradle.kts                             # Root build (plugin declarations)
├── settings.gradle.kts                          # Module list
├── gradle.properties
├── gradlew, gradlew.bat                         # Gradle wrapper scripts
├── README.md
├── LICENSE                                      # MIT
└── FUTURE.md                                    # Deferred features
```
