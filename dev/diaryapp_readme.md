# DiaryApp - README draft (dev copy)

This is the working draft of the project README. The published version lives at the repo root: `../README.md`.

Update this file first when iterating on README copy, then sync to root.

## Pitch (one-liner candidates)

- "An Android diary app: write entries, attach photos, search, pin favourites, with a writing-streak heatmap and biometric lock."
- "Modern-stack Kotlin diary app: Room, MVVM, WorkManager, Espresso tests, GitHub Actions CI."

## Talking points for interviews

- Migrated storage layer from SharedPreferences + Gson to Room without losing user data (one-shot migration on first launch).
- Refactored a 371-line god-fragment into a RecyclerView + Adapter + dedicated ViewModel.
- Added WorkManager periodic worker for daily reminders. Survives reboot and Doze.
- Biometric lock using `androidx.biometric.BiometricPrompt`. Falls back to device PIN if no fingerprint enrolled.
- Calendar heatmap implemented as a 7x52 RecyclerView grid with per-cell colour bands derived from entry counts.
- Tests: unit tests for ViewModel filter logic, instrumented tests for Room DAO and a smoke Espresso flow.

## Things to add to the published README later

- [ ] Real screenshots (date picker, entry list, heatmap, biometric prompt, reminder notification)
- [ ] Demo GIF of writing-streak heatmap filling in
- [ ] Architecture diagram in Mermaid (currently ASCII)
- [ ] CI badge URL (after Layer 5)
