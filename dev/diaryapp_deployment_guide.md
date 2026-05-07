# DiaryApp - Deployment Guide

This is an Android app, not a web service. "Deployment" here means three things:
1. Pushing source to GitHub (portfolio visibility)
2. Building a signed release APK (sharable to others)
3. Optionally publishing to Google Play (real distribution)

Most portfolio reviewers only need step 1 plus a downloadable APK.

## 1. GitHub publication (Joel runs these manually)

### Pre-checklist
- [ ] No secrets in committed files (check local.properties is in .gitignore)
- [ ] No keystore files committed (*.jks, *.keystore in .gitignore)
- [ ] README has install + build instructions
- [ ] LICENSE present
- [ ] CI passing locally: `./gradlew lint testDebugUnitTest`

### Commands
```powershell
cd C:\dev\DiaryApp
git status                                   # confirm clean working tree
git log --oneline                            # confirm history is sensible
# Create empty repo named "DiaryApp" on github.com (public, no README)
git remote add origin https://github.com/<your-username>/DiaryApp.git
git push -u origin main
```

### After push
- [ ] Open the repo URL in a browser, verify README renders
- [ ] Check GitHub Actions tab, first CI run should be green within ~5 minutes
- [ ] Add the CI badge URL to README and push again

## 2. Signed release APK (optional but useful)

A signed APK is what you share with friends or upload to Play Store. Debug builds (what `installDebug` produces) are signed with a generic debug key and Android refuses to install them outside a debug context.

### Generate a keystore (do this ONCE, store somewhere safe and never commit)
```powershell
keytool -genkey -v -keystore $HOME\.android-keystores\diaryapp-release.jks `
  -keyalg RSA -keysize 2048 -validity 10000 -alias diaryapp
```

### Configure release signing in app/build.gradle.kts
Read keystore credentials from environment variables, never from a committed file. (We will wire this in Layer 5.)

### Build
```powershell
./gradlew assembleRelease
# Output: app/build/outputs/apk/release/app-release.apk
```

### Distribute
- Upload the APK to the GitHub release page for a tagged version
- Or share the file directly

## 3. Google Play (out of scope for this iteration)

Requires a USD 25 one-time developer account fee, content rating questionnaire, privacy policy URL, screenshots, store listing copy. Skip unless this app actually ships to real users.

## Post-deployment checks

- [ ] APK installs cleanly on a fresh device
- [ ] First launch creates the Room database without crashing
- [ ] Existing SharedPreferences entries (if any) migrated successfully
- [ ] Biometric prompt works on the real device
- [ ] Daily reminder fires (force via WorkManager testing API or wait 24h)
- [ ] No crashes in `adb logcat` during the smoke flow

## Rollback plan

If a release breaks something for users:
1. Tag the last good commit: `git tag -a v0.x.x-good <commit> && git push --tags`
2. Build that tagged commit into a new APK and re-share
3. For Play Store releases, use the Play Console "Halt rollout" or "Roll back" feature

For a portfolio app with no real users, "rollback" is just fixing the bug and pushing again.
