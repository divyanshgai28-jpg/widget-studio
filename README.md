# Widget Studio

An Android app and widget engine inspired by Google's **"Create My Widget"** studio experience, tailored with a tablet-optimized **Material You (Material 3)** design for **Samsung One UI tablets (Galaxy Tab S10 FE)**.

---

## Features

### 1. "Create My Widget" Studio UI (In-App)
- **Responsive Tablet Layout:** Two-pane adaptive layout for widescreen tablet displays (Galaxy Tab S10 FE, 10.9"/12.4" 16:10 aspect ratio) with Navigation Rail, falling back gracefully to bottom navigation on phones.
- **Widget Gallery & Starter Templates:**
  - *Daily Priorities:* Interactive task tracking with completion progress.
  - *Pomodoro Focus Session:* Countdown timer with quick controls.
  - *Galaxy Tab Device Dashboard:* Battery, storage, network status, and greetings.
  - *Daily Formula & Quote:* Creative typography widget.
- **Live Interactive Widget Editor:**
  - Widget size switcher (`2x2` compact vs `4x2` wide tablet).
  - Title and content customization.
  - Corner radius control (`12dp` to `36dp`).
  - Background styling: **Solid Material You** (dynamic tonal surface) vs **One UI Frosted Glass** (translucent frosted glass effect tailored for Samsung Galaxy devices).
  - Accent palette selector (System Dynamic, Samsung One UI Blue, Lavender Sunset, Emerald Mint, Sunset Amber, Midnight Slate).
- **Interactive Home Grid Simulator:**
  - Preview widgets on a simulated Galaxy Tab desktop with customizable One UI wallpapers, status bar, and app dock.
  - Directly test interactivity (checkboxes, timer controls) in the simulator.
  - **"Pin to Galaxy Launcher"** button using `AppWidgetManager.requestPinAppWidget` for 1-tap addition to the home screen.
- **Synced XML / Blueprint Viewer:**
  - Live structured **JSON blueprint** generator with copy-to-clipboard and export.
  - Live generated **Android RemoteViews XML** equivalent for developers.

### 2. Three Real Home Screen Widgets (Jetpack Glance)
1. **Task / Goal Widget (`2x2` & `4x2`):**
   - Interactive home screen checkboxes powered by Glance `ActionCallback` and `PreferencesDataStore`.
   - Tapping any task instantly updates its completed status and refreshes the widget without opening the app.
2. **Focus / Pomodoro Timer Widget (`2x2`):**
   - Live remaining time countdown display, session badge (`ACTIVE` / `IDLE`), and controls.
   - Interactive `Start`/`Pause`, `Reset`, and `+5m` action buttons on the home screen.
3. **Device & Dashboard Widget (`4x2`):**
   - Real-time battery percentage with charging badge, greeting, date, and storage utilization.
   - Tap-to-refresh action callback backed by `WorkManager` for on-demand and periodic background synchronization.

### 3. Architecture & Tech Stack
- **Language:** Kotlin 2.0.21
- **UI Toolkit:** Jetpack Compose + Material 3 (Dynamic Color Schemes)
- **Widgets:** Jetpack Glance 1.1.1 (`glance-appwidget`, `glance-material3`)
- **Persistence:** AndroidX `PreferencesDataStore`
- **Background Sync:** AndroidX `WorkManager` (`CoroutineWorker`)
- **Build System:** Android Gradle Plugin 8.7.3, Gradle 8.14.3, Java 17

---

## Building the Debug APK

Compile the project and assemble the debug APK using the Gradle wrapper:

```bash
./gradlew assembleDebug
```

The compiled APK will be generated at:
```
app/build/outputs/apk/debug/app-debug.apk
```

GitHub Actions automatically builds and uploads this APK as `WidgetStudio-debug-apk` on every push to `main` and manual `workflow_dispatch`.
