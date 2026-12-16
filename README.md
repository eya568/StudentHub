# StudentHub

**Your semester, your way.** StudentHub is a mobile app that helps students keep track of their subjects, tasks and upcoming events, one thing at a time.

## Screenshots

## Screenshots

| Log in | Home | Subjects | Tasks | Profile |
|---|---|---|---|---|
| <img width="180" alt="Log in" src="https://github.com/user-attachments/assets/006b32b2-aee4-4b00-976a-5015495d673b" /> | <img width="180" alt="Home" src="https://github.com/user-attachments/assets/f58de40a-4caf-48b6-805e-11c2fdf53e8f" /> | <img width="180" alt="Subjects" src="https://github.com/user-attachments/assets/fd0fe63b-c742-43e5-8e36-65205863266d" /> | <img width="180" alt="Tasks" src="https://github.com/user-attachments/assets/089acc7b-062e-4dae-a7f3-3a174cb244c7" /> | <img width="180" alt="Profile" src="https://github.com/user-attachments/assets/e0cedb1c-6fb7-4d72-99fe-ed87dac09578" /> |

## Features

- **Account:** sign up, log in, log out and change password
- **Home dashboard:** today's date, a summary of subjects and tasks, and upcoming events
- **Subjects:** add courses with their code and professor
- **Tasks:** add tasks linked to a subject, with a date and priority, and filter them by status (To do, In progress, Done)
- **Preferences:** app language and task list sharing/export

## Tech stack

- **Language:** Java (Java 11)
- **Platform:** Android (minimum SDK 24, target SDK 37)
- **UI:** XML layouts
- **Database:** SQLite (`SQLiteOpenHelper`), stored locally on the device
- **Authentication:** local accounts with hashed passwords
- **Languages:** French (default) and English
- **Build:** Gradle (Kotlin DSL)

## Project structure

```
app/src/main/java/com/example/tp4/
├── App.java     # Startup: applies the language and seeds demo data
├── auth/        # Login, registration, password change
├── data/        # Database, demo data, session
├── home/        # Home dashboard
├── model/       # User, Task, Matiere
├── settings/    # Calendar, notes, profile, language
├── subjects/    # Subjects list, creation, details
├── tasks/       # Tasks and upcoming events
└── util/        # Navigation, messages, validation
```

## Getting started

### Prerequisites

- Android Studio, in a version that supports Android SDK 37
- An emulator or device running Android 7.0 (API 24) or later

### Installation

```bash
git clone https://github.com/eya568/StudentHub.git
```

1. Open the `StudentHub` folder in Android Studio.
2. Wait for the Gradle sync to finish.
3. Select a device or emulator and click **Run**.

### Demo account

The app creates a demo account with sample subjects and tasks at startup:

- **E-mail:** `eya@gmail.com`
- **Password:** `testtest`

## Author

**Eya Soyed** ([@eya568](https://github.com/eya568))
