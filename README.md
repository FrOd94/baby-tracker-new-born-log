# Newborn Log

A calm, modern, **100% offline** Android baby tracker designed for effortless one-handed logging during late-night wake-ups — with **3-layer backup & restore** so your logs survive even uninstall and reinstall.

> Built with Kotlin, Jetpack Compose, Material 3, Room (with explicit schema migrations), and Hilt. **No account, no ads, no Google Play Services required** — compatible with any Android 8.0+ (API 26–35+) phone, foldable, or tablet across all OEMs.

---

## Screenshots

| Log (Bottle Slider) | Log (Nursing Timer) | History |
| :---: | :---: | :---: |
| <img src="docs/screenshots/01-log-bottle.png" width="240" alt="Log screen with baby bottle volume slider and diaper buttons" /> | <img src="docs/screenshots/02-log-breast.png" width="240" alt="Log screen with left and right breastfeeding timer" /> | <img src="docs/screenshots/03-history.png" width="240" alt="History timeline grouped by day with filter chips" /> |

| Trends (7-Day Chart) | Edit Entry Sheet | Settings & Backup |
| :---: | :---: | :---: |
| <img src="docs/screenshots/04-trends.png" width="240" alt="Trends tab showing 7-day milk bar chart and averages" /> | <img src="docs/screenshots/06-edit-sheet.png" width="240" alt="Unified edit sheet with feed type, bottle slider, date, time, and note" /> | <img src="docs/screenshots/05-settings.png" width="240" alt="Settings screen with baby profile, appearance, and 3-layer backup" /> |

---

## Download & Install APK (GitHub Releases)

1. Open the [**Releases**](https://github.com/FrOd94/baby-tracker-new-born-log/releases/latest) page on GitHub.
2. Under **Assets**, download **`baby-tracker-v2.0.0.apk`** (Android 8.0+ / API 26+).
3. *(Optional)* Verify download integrity:
   - **Windows (PowerShell):** `Get-FileHash .\baby-tracker-v2.0.0.apk -Algorithm SHA256`
   - **macOS / Linux:** `sha256sum baby-tracker-v2.0.0.apk`
   - Compare with the SHA-256 checksum listed in the GitHub Release notes.
4. Tap the downloaded `.apk` on your phone to install (allow **Install unknown apps** if prompted).
   - *Upgrading from a debug build?* Back up first (**Settings → Backup & restore**), uninstall the debug app once, install the signed release APK, and restore.

---

## Features

### One-Handed Log Screen
- **Live Status Chips**: At-a-glance elapsed time since last feed, diaper change, and sleep.
- **Today's Overview Card**: Daily bottle volume (`ml`), nursing minutes, diaper breakdown (`W / D / B`), and total sleep duration.
- **Adaptive Feed Controls** (remembers your last selection):
  - **Formula & Pumped**: Signature horizontal baby-bottle **`MilkScrubButton`** with animated meniscus wave fill, graduation tick marks, 10 ml haptic detents, slide-to-adjust, and tap-to-log.
  - **Breast**: Persisted **Left / Right nursing timer** with side switching, pause/resume, and a subtle *"Next"* indicator opposite to the last nursed side. Survives app kills and phone reboots.
- **Live Sleep Timer**: Room-backed start/stop sleep session with an animated active banner. Runs independently of the nursing timer with zero notification permission needed.
- **Quick Diaper Log**: Three high-contrast vector-icon cards (**Wet**, **Dirty**, **Both**) with haptic confirmation and Undo snackbar.

### Rich History & Editing
- **Filter Chips**: `All`, `Feeds`, `Diapers`, and `Sleep`.
- **Day-Grouped Collapsible Timeline**: Today starts expanded; past days stay neatly collapsed with compact daily summaries.
- **Full Entry Editor Sheet**: Edit **date & time** (across midnight boundaries), feed type, bottle volume or L/R nursing minutes, diaper type, optional **notes**, or delete with Undo.

### 7-Day Trends
- **4-Pill Metric Switcher**: `Milk (ml)`, `Nursing (min)`, `Sleep (hrs)`, and `Diapers`.
- **Animated Bar Chart**: Smooth Compose Canvas chart with daily average, 7-day total, and tap-to-inspect daily values.

### Warm Nursery Theme & Baby Profile
- **Soft Sage, Cream & Peach** Material 3 light theme paired with a **low-glare Night-Feed dark mode**.
- Override anytime in **Settings → Appearance** (`System` / `Light` / `Dark`).
- Optional **Baby Name & Birth Date** header displaying live baby age (e.g. `3w 2d`).
- Crisp rounded **vector icons** throughout (no raw emojis) and **adaptive launcher icon** with Android 13+ monochrome themed layer.

---

## Data Persistence Across Uninstall & Reinstall

Uninstalling an Android app normally deletes its private database. **Newborn Log protects your data with 3 independent layers**:

1. **Android Auto Backup & Device Transfer** (`backup_rules.xml` & `data_extraction_rules.xml`)
   - Explicitly backs up `baby-tracker.db` (including `-wal` and `-shm`) and `newborn_log_prefs.xml` for cloud restore and phone-to-phone transfer.
   - Keeps `applicationId = "com.example.babytracker"` so upgrades from older `baby-app` builds preserve all data seamlessly via Room **`MIGRATION_1_2`**.
2. **Automatic Folder Backup (SAF)** — *recommended for local/sideloaded APK reinstalls*
   - In **Settings → Backup & restore → Choose auto-backup folder**, pick any folder (e.g. `Documents/NewbornLogBackup`).
   - Newborn Log automatically writes a debounced `baby-tracker-backup.json` after every change using Android's Storage Access Framework (zero legacy storage permissions needed).
   - After reinstalling, open **Restore** (either from the first-launch banner or Settings) to get everything back.
3. **Manual JSON Export / Import**
   - Export a portable JSON snapshot containing all feeds, diapers, sleep sessions, baby profile, theme, and preferences.
   - Import supports **Merge** (idempotent deduplication — never creates duplicates) or **Replace**.

---

## Universal Android Compatibility

- **Android 8.0+ (`minSdk = 26`, `targetSdk = 35`)** — works on phones, foldables, and tablets (no portrait lock, responsive max-width container, edge-to-edge safe insets).
- **Accessibility-friendly** — flexible card heights (`heightIn`), content descriptions, and respects device 12h/24h clock and locale.
- **No proprietary lock-in** — pure Kotlin/Compose/AndroidX + `org.json` + `DocumentsContract`. Works identically on Pixel, Samsung One UI, Xiaomi HyperOS, OnePlus, Motorola, and de-Googled devices.
- **Minimal permissions** — requires zero runtime permissions (no storage, camera, location, internet, or notification permissions).

---

## Room Schema Migration (`v1 → v2`)

Existing `baby-app` v1 installations upgrade seamlessly without data loss:
- Existing `feeds` rows gain `feedType = 'FORMULA'`, `leftSeconds = 0`, `rightSeconds = 0`, `durationSeconds = 0`, `lastSide = NULL`, `note = NULL`.
- Existing `diapers` rows gain `note = NULL`.
- Adds `sleep_sessions` table (`id`, `startTimestamp`, `endTimestamp`, `note`).
- Schema JSONs are exported to `app/schemas/` (`exportSchema = true`).

---

## Project Structure

```text
app/src/main/java/com/example/babytracker/
├── data/
│   ├── backup/         # BackupSerializer (org.json) & BackupManager (SAF)
│   ├── local/          # Room v2 entities, DAOs, Converters, BabyDatabase & MIGRATION_1_2
│   ├── prefs/          # AppPreferences (profile, theme, active nursing timer, backup URI)
│   ├── BabyRepository.kt
│   └── DefaultBabyRepository.kt
├── di/                 # Hilt DatabaseModule & RepositoryModule
├── domain/             # DayGrouping, TrendsCalculator, TimeFormatting
└── ui/
    ├── history/        # Filter chips, collapsible DayHeader, rich EntryRow cards
    ├── icons/          # Custom rounded Material-style vector icons (NurseryIcons)
    ├── log/            # LogTab, MilkScrubButton, BreastTimerCard, SleepTimerCard, DiaperRow
    ├── main/           # MainActivity, BabyTrackerApp shell, BabyTrackerViewModel
    ├── settings/       # Baby profile, theme selector, 3-layer backup & restore UI
    ├── shared/         # Unified EntryActionsSheet (Date + Time, type, note, Delete)
    ├── theme/          # Warm nursery light/dark Color, Type, Theme
    └── trends/         # Animated 7-day Compose Canvas bar chart
```

---

## Build & Test

Requires JDK 11+ (or Android Studio's bundled JBR) and Android SDK 35 configured in `local.properties`.

```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug
```

On Windows PowerShell:

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
```

The built APK is written to `app\build\outputs\apk\debug\app-debug.apk`.
