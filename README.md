# 📱 Widget Studio • Create My Widget

[![Direct APK Download](https://img.shields.io/badge/Download_APK-WidgetStudio.apk-F96A4A?style=for-the-badge&logo=android&logoColor=white)](https://github.com/divyanshgai28-jpg/widget-studio/releases/latest/download/WidgetStudio.apk)
[![Build Debug APK](https://github.com/divyanshgai28-jpg/widget-studio/actions/workflows/build-apk.yml/badge.svg)](https://github.com/divyanshgai28-jpg/widget-studio/actions/workflows/build-apk.yml)
[![Design](https://img.shields.io/badge/Design-Material_3_Expressive_Peach-F96A4A?style=flat&logo=materialdesign)](https://m3.material.io)
[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B%20(API%2026%2B)-3DDC84?style=flat&logo=android)](https://developer.android.com)
[![Samsung One UI](https://img.shields.io/badge/Optimized-Samsung%20One%20UI%207%20%2F%20Galaxy%20Tab-1259C3?style=flat&logo=samsung)](https://www.samsung.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=flat&logo=kotlin)](https://kotlinlang.org)

An Android application and home screen widget creation experience inspired by Google's **"Create My Widget"**, crafted in Google's **Material 3 Expressive Peach** design system with warm pastel peach clouds, playful bouncy spring animations, curated category cards, and tailored for **Samsung One UI tablets (Galaxy Tab S10 FE, 16:10 aspect ratio)** and Android phones.

---

## 📥 Direct APK Download

Install **Widget Studio** directly onto your Samsung Galaxy tablet or Android phone with a single tap:

### [👉 Download Latest Widget Studio APK (WidgetStudio.apk)](https://github.com/divyanshgai28-jpg/widget-studio/releases/latest/download/WidgetStudio.apk)
### [👉 Mirror: Download WidgetStudio-debug.apk](https://github.com/divyanshgai28-jpg/widget-studio/releases/latest/download/WidgetStudio-debug.apk)

> [!TIP]
> ### 🚀 How to Install on Samsung Galaxy Tab (Galaxy Tab S10 FE) / Android:
>
> 1. **Tap the Direct APK Download link above:**
>    - Your browser will download `WidgetStudio.apk` directly (this is already the pure Android package, **do NOT rename it**).
> 2. **Browser Warning ("File might be harmful"):**
>    - Chrome / Samsung Internet may say: *"File might be harmful. Do you want to download WidgetStudio.apk anyway?"*
>    - Tap **"Download anyway"**.
> 3. **Open and Install:**
>    - Tap the download notification, OR open Samsung **My Files** -> tap the **"Installation files (APKs)"** category tile -> tap `WidgetStudio.apk`.
> 4. **Permission Prompt ("Install unknown apps"):**
>    - If prompted: tap **Settings** -> toggle **"Allow from this source"** for your browser or My Files -> tap Back and tap **Install**.
> 5. **Play Protect Warning ("Blocked by Play Protect" / "Unsafe app blocked"):**
>    - Because this is an open-source debug build created directly from source, Play Protect will display a prompt: *"Play Protect doesn't recognize this app's developer."*
>    - Tap **"More details"** (small text below the warning) -> tap **"Install anyway"**!
>    - *(Note: If you tap "Got it", Android cancels the installation and displays "Something went wrong" / "App not installed").*
>
> ---
>
> #### ⚠️ Did you try renaming a `.zip` to `.apk` and get *"Something went wrong"* or *"Problem parsing package"*?
> - If you downloaded a `.zip` file (such as the GitHub Actions artifact `WidgetStudio-debug-apk.zip` or the GitHub repository zip):
>   - **Renaming `.zip` to `.apk` will NOT work.** Renaming only changes the file label; Android's Package Installer cannot read an APK that is wrapped inside a zip archive, which triggers the Samsung warning and causes *"There was a problem parsing the package"*.
>   - **The Fix:** Either tap **Extract** on the `.zip` file in My Files to extract the real `app-debug.apk` from inside, OR simply tap the **[👉 Direct Download WidgetStudio.apk](https://github.com/divyanshgai28-jpg/widget-studio/releases/latest/download/WidgetStudio.apk)** link above!

---

## ✨ "Create My Widget" with AI

Type any idea in plain English, and Widget Studio's AI will write whatever you want it to write, style the widget, and construct it live:

### How It Works:
1. Navigate to the **"AI Studio"** tab in the app or tap **"✨ Ask AI"** from the gallery banner.
2. Enter your natural language prompt. For example:
   - *"Create a 4x2 frosted glass widget called 'Hydration Hero' with 4 glasses of water tasks in mint emerald theme"*
   - *"A 2x2 sunset amber quote widget with Marcus Aurelius stoic mindset saying and rounded corners"*
   - *"A 2x2 violet neon focus timer for 45 minutes study session with flow state subtitle"*
   - *"A 4x2 frosted glass workout planner with Bench Press, Barbell Squats, and Protein Shake"*
   - *"A 4x2 midnight slate cyber dashboard showing system battery, storage and performance stats"*
3. Tap **"✨ Generate My Widget"**.
4. The AI parses your intent, writes the custom copy/tasks/timer/quote, styles the corner radius, selects the color palette (**Samsung Blue, Emerald Mint, Lavender Sunset, Sunset Amber, Midnight Slate, or System Dynamic**), and applies **One UI Frosted Glass** or **Solid Material You**.
5. Test the live widget interactively in the preview card, tap **"Pin to Launcher"** to place it on your home screen, or fine-tune it in the **Editor**!

### Dual-Engine AI Architecture:
- **Built-in Neural Semantic Engine:** Runs 100% locally on your device. Fast, deterministic, zero latency, and requires no API key or network connection.
- **Optional Google Gemini Cloud LLM:** Enter your personal Gemini API key in settings to unlock cloud LLM creativity with complex copywriting and custom formatting.

---

## 🎨 Core Features

### 1. In-App Studio UI
- **Responsive Tablet Experience:** Responsive two-pane layout for Galaxy Tab S10 FE (10.9" / 12.4" 16:10 screens) with a sleek Navigation Rail and persistent live inspector.
- **Interactive Home Grid Simulator:** Place your widgets onto a simulated Samsung Galaxy Tab home screen with customizable One UI wallpapers, status bar, and app dock.
- **1-Tap Launcher Pinning:** Pin widgets directly to the real Samsung One UI Home launcher using `AppWidgetManager.requestPinAppWidget`.
- **Live Blueprint & Android XML Viewer:** Inspect the live structured JSON blueprint and copy generated Android RemoteViews XML for developers.

### 2. Four Real Home Screen Widgets (Jetpack Glance)
All four widgets are native home screen providers registered with Glance receivers:
1. **Interactive Tasks & Goals Widget (`2x2` & `4x2`):** Real interactive home screen checkboxes using Glance `ActionCallback` and `PreferencesDataStore`. Tapping a task toggles its checked state immediately without launching the app.
2. **Pomodoro Focus Timer Widget (`2x2`):** Countdown session display with interactive `Start`/`Pause`, `Reset`, and `+5m` controls right on your home screen.
3. **Galaxy Tab Device Dashboard Widget (`4x2`):** Live battery percentage, charging indicator, available storage, and a tap-to-refresh action backed by `WorkManager` background workers.
4. **Daily Insight & Custom Cards Widget (`2x2` & `4x2`):** Displays your AI-written quotes, affirmations, notes, and mantras with customizable typography and One UI frosted glass transparency.

---

## 🛠️ Architecture & Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Kotlin 2.0.21 |
| **UI Toolkit** | Jetpack Compose (BOM 2024.10.01) + Material 3 Dynamic Colors |
| **Home Screen Widgets** | Jetpack Glance 1.1.1 (`glance-appwidget`, `glance-material3`) |
| **Local Persistence** | AndroidX `PreferencesDataStore` 1.1.1 |
| **Background Scheduling** | AndroidX `WorkManager` 2.10.0 (`CoroutineWorker`) |
| **JSON Serialization** | Kotlinx Serialization 1.7.3 & Android `org.json` |
| **Build & CI/CD** | Android Gradle Plugin 8.7.3, Gradle 8.14.3, GitHub Actions |

---

## 💻 Building from Source

To compile the debug APK locally:

```bash
# Clone the repository
git clone https://github.com/divyanshgai28-jpg/widget-studio.git
cd widget-studio

# Assemble debug APK
./gradlew assembleDebug
```

The output APK will be generated at:
```
app/build/outputs/apk/debug/app-debug.apk
```
