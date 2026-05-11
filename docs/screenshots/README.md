# Screenshots

Drop device screenshots here with these filenames so the README links resolve:

- `write.png`   — Write tab with a draft in progress
- `browse.png`  — Browse tab showing a few entries
- `heatmap.png` — Stats tab with the calendar heatmap

Recommended: 1080×2400 (a clean Pixel 6/7 screenshot). Anything in that aspect ratio works.

How to grab one quickly with the emulator running:

```
adb shell screencap -p /sdcard/write.png
adb pull /sdcard/write.png docs/screenshots/write.png
```

Or on Android Studio: **Logcat → Camera icon → Save** while the app is in the foreground.
