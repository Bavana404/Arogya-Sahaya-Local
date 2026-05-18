# Arogya-Sahaya Local

Android app for the MindMatrix VTU internship PRD: a local-first healthcare companion for rural and elderly patients.

- GitHub: https://github.com/Bavana404/Arogya-Sahaya-Local
- Live preview: https://bavana404.github.io/Arogya-Sahaya-Local/

## What Is Implemented

- Medical profile with age, village, chronic conditions, emergency contact, and ASHA worker contact.
- Pill reminders with large controls, morning/afternoon/night slots, and a local prescription parser.
- Exact `AlarmManager` reminders with notification channel, boot/time-change rescheduling, and daily re-scheduling after each alert.
- ASHA Connect calendar with simulated local health camp data.
- Vitals log for blood pressure, glucose, and heart rate.
- 7-entry trend chart using MPAndroidChart.
- Emergency SOS screen that opens the dialer or SMS composer with local profile data.
- Room database and `HealthRepository` for local persistence and repository-pattern data handling.
- High-contrast Compose UI with larger text and simple navigation for elderly accessibility.

## Project Structure

- `app/src/main/java/com/mindmatrix/arogyasahaya/data` - Room entities, DAO, database, repository.
- `app/src/main/java/com/mindmatrix/arogyasahaya/reminders` - notification and exact alarm scheduling.
- `app/src/main/java/com/mindmatrix/arogyasahaya/ui` - ViewModel, dose slots, local prescription parser.
- `app/src/main/java/com/mindmatrix/arogyasahaya/MainActivity.kt` - Compose screens and navigation.

## Build

Open this folder in Android Studio, let Gradle sync, then run the `app` configuration on a device or emulator.

The current machine session does not expose `java`, `gradle`, or `ANDROID_HOME` in PATH, so a local command-line build could not be executed here.
