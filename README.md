# MAX LEVEL Fitness
Android v1.2 — offline fitness journal with personalized baseline assessments, customizable workouts, timers, manual rep counting and local history. No personal records included.

Build with Gradle 8.9, JDK 17, Android SDK 35: `gradle assembleDebug`. GitHub Actions provides an installable debug APK artifact. Extract the ZIP and install app-debug.apk on Android 6+. Export JSON backups before uninstalling. Cloud sync and physical device testing are pending. This is not a production-signed release.

V1.2 adds full-body, split, custom and adaptive workout modes, configurable weekly intensity, optional recovery work and daily exercise completion. Existing local backup schema is compatible. Debug builds on different runners may have different signing keys; export a JSON backup before any uninstall, then import it after reinstalling.
