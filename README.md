# MAX LEVEL Fitness
Android v1.2 — offline fitness journal with personalized baseline assessments, customizable workouts, timers, manual rep counting and local history. No personal records included.

Build with Gradle 8.9, JDK 17, Android SDK 35: `gradle assembleDebug`. GitHub Actions provides an installable debug APK artifact. Extract the ZIP and install app-debug.apk on Android 6+. Export JSON backups before uninstalling. Cloud sync and physical device testing are pending. This is not a production-signed release.

V1.2 adds full-body, split, custom and adaptive workout modes, configurable weekly intensity, optional recovery work and daily exercise completion. Existing local backup schema is compatible. Debug builds on different runners may have different signing keys; export a JSON backup before any uninstall, then import it after reinstalling.

V1.3 guided workouts: per-exercise drills, warm-up, work timers, optional counters, rest, actual result review, local session resume, workout history and modest progression. Benchmark records are separate. Research basis: ACSM 2026 overview https://pmc.ncbi.nlm.nih.gov/articles/PMC12965823/ ; ACSM endurance guidelines https://pubmed.ncbi.nlm.nih.gov/11828249/ ; shuttle review https://pubmed.ncbi.nlm.nih.gov/36643836/ ; rope review https://pubmed.ncbi.nlm.nih.gov/36121177/ . Exact workout prescriptions are conservative heuristics, not validated for these specific users. Device testing and release signing pending.

Guided session includes a 3-second preparation countdown and native short start/end tone. Screen stays on while the Android app is open. Timer starts and stops are manual for shuttle and untimed reps; paced and rope intervals finish by timer. No camera or motion sensor counting.
