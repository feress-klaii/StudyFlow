# StudyFlow

A simple Android study planner built with Kotlin and Jetpack Compose. StudyFlow helps you organize subjects and tasks, run 25-minute study sessions, receive deadline reminders, and review your weekly study progress.

## Features

- **Subject management** — create subjects and assign colors automatically
- **Task planning** — add tasks, deadlines, and low/medium/high priorities
- **Weekly task view** — group tasks by deadline day
- **Completion tracking** — mark tasks as complete or delete them
- **Pomodoro timer** — run a 25-minute study timer for each subject
- **Study statistics** — view completed tasks and minutes studied by subject for the current week
- **Deadline reminders** — schedule a notification one hour before a task deadline
- **Offline storage** — persist subjects, tasks, and study sessions with Room

## Tech Stack

- Kotlin
- Jetpack Compose
- Material 3
- Room database
- AndroidX Lifecycle and ViewModel
- Kotlin Coroutines and Flow
- Navigation Compose
- Android WorkManager
- Gradle Kotlin DSL
- KSP

## Requirements

- Android Studio with Android SDK support
- JDK 11
- Android SDK 37
- A device or emulator running Android 7.0 (API 24) or higher

## Getting Started

1. Clone the repository:

   ```bash
   git clone https://github.com/feress-klaii/StudyFlow.git
   cd StudyFlow
   ```

2. Open the project in Android Studio.

3. Let Gradle synchronize the project dependencies.

4. Run the `app` configuration on an emulator or Android device.

## Build From the Command Line

On macOS/Linux:

```bash
./gradlew assembleDebug
```

On Windows:

```bat
gradlew.bat assembleDebug
```

The debug APK is generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

To run tests:

```bash
./gradlew test
```

## Usage

1. Open the **Subjects** tab and add at least one subject.
2. Open **Tasks**, tap the `+` button, enter a title, choose a subject and priority, and set a deadline.
3. Complete or remove tasks using the task list controls.
4. Open **Timer**, select a subject, and start the 25-minute session timer.
5. Open **Stats** to review completed tasks and this week's study time.

## Project Structure

```text
StudyFlow/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/com/example/studyflow/
│           ├── AppDatabase.kt
│           ├── AppViewModel.kt
│           ├── Daos.kt
│           ├── Entities.kt
│           ├── MainActivity.kt
│           ├── Reminder.kt
│           └── Screens.kt
├── build.gradle.kts
├── gradle.properties
└── gradle/libs.versions.toml
```

## Architecture Overview

- `Screens.kt` contains the Compose UI and navigation between Tasks, Subjects, Timer, and Stats.
- `AppViewModel.kt` coordinates UI state, Room operations, and the study timer.
- `Entities.kt` defines the Room entities for subjects, tasks, and study sessions.
- `Daos.kt` exposes database operations as suspend functions or reactive Flow values.
- `AppDatabase.kt` creates the `studyflow.db` Room database.
- `Reminder.kt` schedules task reminder work with WorkManager.

## Storage and Permissions

StudyFlow stores data locally in a Room database named `studyflow.db`. No account or network connection is required for the core features.

On Android 13 and newer, the app requests notification permission so WorkManager can display deadline reminders.

## Contributing

Contributions are welcome.

1. Fork the repository.
2. Create a feature branch.
3. Make your changes and add tests where appropriate.
4. Run the Gradle test task.
5. Open a pull request describing your changes.

## License

No license has been added to this repository yet. Add a license before redistributing or using this project in a larger distribution.
