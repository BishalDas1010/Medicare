# 💊 Madicare - Medicine Tracker & Alarm Reminder App

**Madicare** is a complete, production-grade Android application built with **Kotlin** and **Jetpack Compose**. It helps users manage daily medication schedules, receive loud full-screen alarm reminders, track remaining pill inventory, log doctor visits, monitor adherence statistics, and manage family health care—all backed by **Room Database** and **Hilt Dependency Injection**.

---

## 📑 Table of Contents
1. [✨ Feature Summary & File Mapping Table](#-feature-summary--file-mapping-table)
2. [🏗️ App Architecture & Complete Data Flow](#️-app-architecture--complete-data-flow)
3. [⚡ Hilt Dependency Injection Architecture](#-hilit-dependency-injection-architecture)
4. [🔔 Alarm, Broadcast & Notification System Flow](#-alarm-broadcast--notification-system-flow)
5. [🗄️ Database Architecture & Schema (Room DB)](#️-database-architecture--schema-room-db)
6. [📱 Screens & Detailed Code Component Mapping](#-screens--detailed-code-component-mapping)
7. [🛠️ Tech Stack & Libraries](#️-tech-stack--libraries)
8. [🚀 How to Build & Run the App](#-how-to-build--run-the-app)

---

## ✨ Feature Summary & File Mapping Table

| Feature Category | Feature Name | Description | Key Code / Screen Files |
| :--- | :--- | :--- | :--- |
| **📅 Daily Schedule** | **Home Dashboard** | Displays today's medicines grouped by schedule with real-time status (**Taken**, **Next**, **Upcoming**). Includes interactive weekly calendar date selector. | [`Home.kt`](app/src/main/java/com/example/madicare/UI/home/Home.kt), [`HomeViewmodel.kt`](app/src/main/java/com/example/madicare/UI/home/HomeViewmodel.kt) |
| **💊 Medicine Management** | **My Medicines List** | View all stored medicines with status filters (**All**, **Active**, **Completed**) and pill count progress bars. | [`Mymedicine.kt`](app/src/main/java/com/example/madicare/UI/Medicines/Mymedicine.kt), [`MedicineViewmodel.kt`](app/src/main/java/com/example/madicare/UI/Medicines/MedicineViewmodel.kt) |
| **➕ Custom Entry** | **Add / Edit Medicine** | Interactive form to enter medicine name, dosage, frequency, times of day, pill color, bottle graphics, and total pack count. | [`MedicineAdd.kt`](app/src/main/java/com/example/madicare/UI/Medicines/madicine_ADD/MedicineAdd.kt), [`MedicineViewmodel.kt`](app/src/main/java/com/example/madicare/UI/Medicines/madicine_ADD/MedicineViewmodel.kt) |
| **🔎 Medicine Details** | **Detailed View** | Inspect remaining pill percentage, dosage instructions, schedule time, edit details, or delete medicine. | [`MedicineDetailsScreen.kt`](app/src/main/java/com/example/madicare/UI/MedicineDetails/MedicineDetailsScreen.kt), [`MedicineDetailsViewModel.kt`](app/src/main/java/com/example/madicare/UI/MedicineDetails/MedicineDetailsViewModel.kt) |
| **🚨 Alarms & Notifications** | **Full-Screen Alarm** | Triggers loud looping ringtone with full-screen activity over lock screen. Provides **Taken ✅**, **Not Taken ❌**, and **Snooze 💤 (5m)** buttons. | [`AlarmActivity.kt`](app/src/main/java/com/example/madicare/UI/alarm/AlarmActivity.kt), [`MedicineAlarmReceiver.kt`](app/src/main/java/com/example/madicare/notification/MedicineAlarmReceiver.kt), [`MedicineAlarmScheduler.kt`](app/src/main/java/com/example/madicare/notification/MedicineAlarmScheduler.kt), [`NotificationHelper.kt`](app/src/main/java/com/example/madicare/notification/NotificationHelper.kt) |
| **🧪 System Diagnostics** | **Reminder Test Hub** | Diagnostic tool to run instant alarm tests, background notification checks, and inspect execution logs in real-time. | [`ReminderTestScreen.kt`](app/src/main/java/com/example/madicare/UI/ReminderTest/ReminderTestScreen.kt), [`ReminderTestViewModel.kt`](app/src/main/java/com/example/madicare/UI/ReminderTest/ReminderTestViewModel.kt) |
| **📊 Reports** | **Adherence Analytics** | Visual summary of overall dose compliance, taken vs missed history, and monthly adherence statistics. | [`Reportscreen.kt`](app/src/main/java/com/example/madicare/UI/report/Reportscreen.kt), [`ReportViewModel.kt`](app/src/main/java/com/example/madicare/UI/report/ReportViewModel.kt) |
| **👨‍👩‍👧 Family Care** | **Family Members** | Manage family members' medication schedules and health tracking in one unified place. | [`Fmailymemeber.kt`](app/src/main/java/com/example/madicare/UI/familymemeber/Fmailymemeber.kt) |
| **👤 Profile & Health Info** | **User Profile & Health** | Manage personal information, blood group, height, weight, known allergies, and existing medical conditions. | [`MyProfile.kt`](app/src/main/java/com/example/madicare/Setting/settings/Profile/MyProfile.kt), [`SettingsScreen.kt`](app/src/main/java/com/example/madicare/Setting/settings/SettingsScreen.kt) |
| **🔐 Authentication** | **Login & Onboarding** | Welcome onboarding screens and user authentication flow. | [`Onbordingscren.kt`](app/src/main/java/com/example/madicare/UI/Onbordingscreen/Onbordingscren.kt), [`loginScreen.kt`](app/src/main/java/com/example/madicare/UI/loginScreen.kt) |

---

## 🏗️ App Architecture & Complete Data Flow

Madicare strictly follows Android's recommended architecture guidelines: **MVVM (Model-View-ViewModel)** combined with **Unidirectional Data Flow (UDF)** and **Repository Pattern**.

### 📐 Overall System Data Flow Diagram

```mermaid
graph TD
    A[📱 Jetpack Compose UI e.g., Home.kt / Mymedicine.kt] -->|1. User Interaction / Event| B[🧠 ViewModel e.g., HomeViewmodel.kt]
    B -->|2. Invoke Suspend / Coroutine Function| C[📦 MedicareRepository]
    C -->|3. Query / Mutation Request| D[🗄️ MedicareDao]
    D -->|4. SQL Execution| E[(💾 Room AppDatabase / SQLite)]
    E -.->|5. Reactive Flow Emission / SQLite Cursor| D
    D -.->|6. Flow emits List / Entity| C
    C -.->|7. Flow collected into StateFlow| B
    B -.->|8. State Update _uiState.value| A
    A -->|9. Recomposition & UI Render| A
```

### 🔄 Step-by-Step Data Flow Breakdown

1. **User Action (UI Layer)**:
   - The user performs an action on a Compose screen (e.g., clicks "Mark as Taken" on [`Home.kt`](app/src/main/java/com/example/madicare/UI/home/Home.kt) or adds a medicine on [`MedicineAdd.kt`](app/src/main/java/com/example/madicare/UI/Medicines/madicine_ADD/MedicineAdd.kt)).
2. **ViewModel Processing**:
   - The UI invokes a method on the corresponding ViewModel (e.g., [`HomeViewmodel.kt`](app/src/main/java/com/example/madicare/UI/home/HomeViewmodel.kt) or [`MedicineViewmodel.kt`](app/src/main/java/com/example/madicare/UI/Medicines/MedicineViewmodel.kt)).
   - The ViewModel launches a coroutine (`viewModelScope.launch`) to execute the business logic off the main thread.
3. **Repository Layer (Single Source of Truth)**:
   - The ViewModel calls [`MedicareRepository.kt`](app/src/main/java/com/example/madicare/DATABASE/MedicareRepository.kt).
   - The repository abstracts data sources (Room database) and handles data transformations.
4. **DAO & Room Database**:
   - The repository calls methods on [`DAO.kt`](app/src/main/java/com/example/madicare/DATABASE/DAO.kt).
   - Room executes SQL queries against [`AppDatabase.kt`](app/src/main/java/com/example/madicare/DATABASE/AppDatabase.kt).
5. **Reactive State Emission (Flow to StateFlow)**:
   - Database queries return `kotlinx.coroutines.flow.Flow`.
   - The repository and ViewModel collect these flows, converting them into Compose-compatible `StateFlow` (`_uiState.asStateFlow()`).
6. **UI Rendering**:
   - The Compose UI observes the `State` via `collectAsState()` and automatically recomposes to display the updated data.

---

## ⚡ Hilt Dependency Injection Architecture

Madicare uses **Google Hilt** for compile-time dependency injection, eliminating boilerplate code for creating database instances, repositories, and ViewModels.

### 🛠️ Hilt Wireup Hierarchy

```mermaid
graph LR
    App[MadicareApplication @HiltAndroidApp] --> Mod[DatabaseModule @Module]
    Mod --> DB[AppDatabase @Provides]
    Mod --> DAO[MedicareDao @Provides]
    DAO --> Repo[MedicareRepository @Inject]
    Repo --> VM[ViewModels @HiltViewModel]
    VM --> UI[@AndroidEntryPoint Activities & Composables]
```

### Key DI Files:
1. **[`MadicareApplication.kt`](app/src/main/java/com/example/madicare/MadicareApplication.kt)**:
   - Annotated with `@HiltAndroidApp`, serving as the application-level dependency container.
2. **[`DatabaseModule.kt`](app/src/main/java/com/example/madicare/DATABASE/HiltModules/DatabaseModule.kt)**:
   - Annotated with `@Module` and `@InstallIn(SingletonComponent::class)`.
   - Provides singleton instances of [`AppDatabase.kt`](app/src/main/java/com/example/madicare/DATABASE/AppDatabase.kt) and [`DAO.kt`](app/src/main/java/com/example/madicare/DATABASE/DAO.kt).
3. **[`MedicareRepository.kt`](app/src/main/java/com/example/madicare/DATABASE/MedicareRepository.kt)**:
   - Annotated with `@Singleton` and `@Inject constructor(private val dao: MedicareDao)`.
4. **ViewModels**:
   - Annotated with `@HiltViewModel` and `@Inject constructor(private val repository: MedicareRepository)`.
5. **Activities & Entry Points**:
   - [`MainActivity.kt`](app/src/main/java/com/example/madicare/MainActivity.kt) and [`AlarmActivity.kt`](app/src/main/java/com/example/madicare/UI/alarm/AlarmActivity.kt) are annotated with `@AndroidEntryPoint`.

---

## 🔔 Alarm, Broadcast & Notification System Flow

Madicare's alarm system guarantees that medication reminders trigger precisely at scheduled times, even if the device is locked, in Do Not Disturb mode, or restarted.

### ⏱️ Alarm Trigger & Handling Sequence Diagram

```mermaid
sequenceDiagram
    autonumber
    participant AddScreen as MedicineAdd.kt
    participant Scheduler as MedicineAlarmScheduler.kt
    participant AM as Android AlarmManager
    participant Receiver as MedicineAlarmReceiver.kt
    participant Helper as NotificationHelper.kt
    participant AlarmAct as AlarmActivity.kt
    participant DB as AppDatabase / DAO

    AddScreen->>Scheduler: scheduleAlarm(medicineId, triggerTime)
    Scheduler->>AM: setAlarmClock(triggerTime, pendingIntent)
    Note over AM: Device reaches scheduled time
    AM->>Receiver: onReceive() Broadcast Trigger
    Receiver->>Helper: showFullScreenNotification()
    Receiver->>AlarmAct: Launch FullScreen Intent (Over LockScreen)
    Note over AlarmAct: Play Looping Alarm Sound & Vibrate
    AlarmAct->>Receiver: User clicks "Taken ✅"
    Receiver->>DB: updatePillCount() & markAsTaken()
    Receiver->>Helper: stopAlarmSound() & cancelNotification()
```

### Key Alarm & Notification Files:
1. **[`MedicineAlarmScheduler.kt`](app/src/main/java/com/example/madicare/notification/MedicineAlarmScheduler.kt)**:
   - Uses `AlarmManager.setAlarmClock()` to schedule exact, high-priority system alarms.
   - Manages repeating alarms and snooze intents.
2. **[`MedicineAlarmReceiver.kt`](app/src/main/java/com/example/madicare/notification/MedicineAlarmReceiver.kt)**:
   - Extends `BroadcastReceiver`.
   - Handles incoming alarm broadcasts and device reboot (`BOOT_COMPLETED`) events to reschedule active alarms.
   - Handles notification action clicks (**Taken**, **Snooze**, **Dismiss**).
3. **[`NotificationHelper.kt`](app/src/main/java/com/example/madicare/notification/NotificationHelper.kt)**:
   - Creates high-priority notification channels (`IMPORTANCE_HIGH`) with custom sound and vibration.
   - Manages ringtone playback (`RingtoneManager`).
4. **[`AlarmActivity.kt`](app/src/main/java/com/example/madicare/UI/alarm/AlarmActivity.kt)**:
   - Full-screen interactive alarm window that wakes up the device and displays over the lock screen (`turnScreenOn`, `showWhenLocked`).

---

## 🗄️ Database Architecture & Schema (Room DB)

Madicare uses **Room Database** (`AppDatabase.kt`) with SQLite persistence, exposing data via reactive Coroutines `Flow`.

### 🗃️ Entity Relationship Diagram

```mermaid
erDiagram
    medicine_details {
        long mediId PK
        string medicineName
        string dosageForm
        int totalTabletsInPack
        int remainingTablets
        string time
        boolean isTaken
        string color
    }

    Profile_details {
        long id PK
        string person_Frist_nameval
        string person_Last_name
        string phoneNumber
        string emailaddress
    }

    health_info {
        long userId PK
        string bloodGroup
        string height
        string weight
        string knownAllergies
    }

    doctor_visits {
        long visitId PK
        string drName
        string specialization
        long visitDate
        string clinicAddress
    }

    test_results {
        string testId PK
        string testName
        string status
        long executionTime
    }

    reminder_event_logs {
        long id PK
        long timestamp
        string eventType
        string details
        boolean isSuccess
    }
```

### Key Database Files:
1. **[`AppDatabase.kt`](app/src/main/java/com/example/madicare/DATABASE/AppDatabase.kt)**: Room database definition defining entities and migration strategies.
2. **[`DAO.kt`](app/src/main/java/com/example/madicare/DATABASE/DAO.kt)**: Data Access Object containing SQL queries (`@Query`, `@Insert`, `@Update`, `@Delete`) returning `Flow` and suspend functions.
3. **[`database.kt`](app/src/main/java/com/example/madicare/DATABASE/database.kt)**: Contains data entity definitions (`MedicineEntity`, `ProfileEntity`, `HealthInfoEntity`, `DoctorVisitEntity`, etc.).
4. **[`MedicareRepository.kt`](app/src/main/java/com/example/madicare/DATABASE/MedicareRepository.kt)**: Central repository bridging DAO data sources with ViewModels.

---

## 📱 Screens & Detailed Code Component Mapping

Here is the complete mapping of user screens, navigation routes, ViewModels, and underlying files:

```
┌────────────────────────────────────────────────────────────────────────┐
│                        MAIN NAVIGATION (MainScreen.kt)                 │
├──────────────┬──────────────────┬──────────────┬────────┬──────────────┤
│  📅 Home     │  💊 My Medicines │  📊 Reports  │ 👨‍👩‍👧 Family│  ⚙️ More/Set │
└──────┬───────┴────────┬─────────┴──────┬───────┴───┬────┴──────┬───────┘
       │                │                │           │           │
       ▼                ▼                ▼           ▼           ▼
   Home.kt          Mymedicine.kt    Reportscreen.kt Family...   SettingsScreen.kt
   HomeViewmodel    MedicineViewmodel ReportViewModel Fmailymemeber MyProfile.kt
```

### 1. Navigation & Shell Files
- **[`MainActivity.kt`](app/src/main/java/com/example/madicare/MainActivity.kt)**: App entry point, sets up window themes and Hilt `@AndroidEntryPoint`.
- **[`MainScreen.kt`](app/src/main/java/com/example/madicare/Navigation/MainScreen.kt)**: Hosts bottom navigation bar and Jetpack Navigation `NavHost`.
- **[`bottombar.kt`](app/src/main/java/com/example/madicare/Navigation/bottombar.kt)**: Defines navigation routes (`Screen` sealed class) and floating custom bottom bar.

### 2. Feature Screens & ViewModels
- **Home Feature**:
  - UI: [`Home.kt`](app/src/main/java/com/example/madicare/UI/home/Home.kt)
  - ViewModel: [`HomeViewmodel.kt`](app/src/main/java/com/example/madicare/UI/home/HomeViewmodel.kt)
- **Medicines List Feature**:
  - UI: [`Mymedicine.kt`](app/src/main/java/com/example/madicare/UI/Medicines/Mymedicine.kt)
  - ViewModel: [`MedicineViewmodel.kt`](app/src/main/java/com/example/madicare/UI/Medicines/MedicineViewmodel.kt)
- **Add / Edit Medicine Feature**:
  - UI: [`MedicineAdd.kt`](app/src/main/java/com/example/madicare/UI/Medicines/madicine_ADD/MedicineAdd.kt)
  - ViewModel: [`MedicineViewmodel.kt`](app/src/main/java/com/example/madicare/UI/Medicines/madicine_ADD/MedicineViewmodel.kt)
- **Medicine Details Feature**:
  - UI: [`MedicineDetailsScreen.kt`](app/src/main/java/com/example/madicare/UI/MedicineDetails/MedicineDetailsScreen.kt) & [`medicineDetails.kt`](app/src/main/java/com/example/madicare/UI/medicineDetails/medicineDetails.kt)
  - ViewModel: [`MedicineDetailsViewModel.kt`](app/src/main/java/com/example/madicare/UI/MedicineDetails/MedicineDetailsViewModel.kt) & [`MedicineDeatils_Viewemodel.kt`](app/src/main/java/com/example/madicare/UI/medicineDetails/MedicineDeatils_Viewemodel.kt)
- **Reports & Adherence Feature**:
  - UI: [`Reportscreen.kt`](app/src/main/java/com/example/madicare/UI/report/Reportscreen.kt)
  - ViewModel: [`ReportViewModel.kt`](app/src/main/java/com/example/madicare/UI/report/ReportViewModel.kt)
- **Family Care Feature**:
  - UI: [`Fmailymemeber.kt`](app/src/main/java/com/example/madicare/UI/familymemeber/Fmailymemeber.kt)
- **Settings & Profile Feature**:
  - UI: [`SettingsScreen.kt`](app/src/main/java/com/example/madicare/Setting/settings/SettingsScreen.kt), [`MyProfile.kt`](app/src/main/java/com/example/madicare/Setting/settings/Profile/MyProfile.kt)
- **Diagnostic Test Center**:
  - UI: [`ReminderTestScreen.kt`](app/src/main/java/com/example/madicare/UI/ReminderTest/ReminderTestScreen.kt)
  - ViewModel: [`ReminderTestViewModel.kt`](app/src/main/java/com/example/madicare/UI/ReminderTest/ReminderTestViewModel.kt)
- **Alarm Alert Activity**:
  - UI: [`AlarmScreen.kt`](app/src/main/java/com/example/madicare/UI/alarm/AlarmScreen.kt)
  - Activity: [`AlarmActivity.kt`](app/src/main/java/com/example/madicare/UI/alarm/AlarmActivity.kt)
- **Authentication & Onboarding**:
  - UI: [`loginScreen.kt`](app/src/main/java/com/example/madicare/UI/loginScreen.kt), [`Onbordingscren.kt`](app/src/main/java/com/example/madicare/UI/Onbordingscreen/Onbordingscren.kt)

---

## 🛠️ Tech Stack & Libraries

| Library / Tool | Purpose in Madicare |
| :--- | :--- |
| **Kotlin** | 100% modern statically typed language |
| **Jetpack Compose** | Declarative native UI toolkit |
| **Material 3** | Design components, color schemes, cards, and typography |
| **Google Hilt** | Compile-time dependency injection |
| **Room Database** | Type-safe SQLite persistence with Flow support |
| **Coroutines & Flow** | Asynchronous operations and reactive streams |
| **Jetpack Navigation Compose** | Single-activity screen routing and deep linking |
| **Android AlarmManager** | Precise exact alarm scheduling |

---

## 🚀 How to Build & Run the App

### Prerequisites
- **Android Studio** (Ladybug, Jellyfish, or newer).
- **JDK 11** or higher.
- **Minimum SDK**: API 24 (Android 7.0 Nougat).
- **Target SDK**: API 37.

### Step-by-Step Instructions
1. **Open Project**:
   - Open Android Studio, select **File > Open**, and choose the `/home/vishal/Android_projects/Madicare` root directory.
2. **Sync Gradle**:
   - Allow Android Studio to sync Gradle files and download required dependencies.
3. **Run on Device / Emulator**:
   - Connect a physical Android device or start an Android Emulator.
   - Click the green **Run (▶️)** button in Android Studio or press `Shift + F10`.
4. **Runtime Permissions**:
   - Grant **Notifications** (`POST_NOTIFICATIONS`) and **Exact Alarms** (`SCHEDULE_EXACT_ALARM`) when prompted to enable reliable full-screen alarm reminders.

---
*Developed with ❤️ for reliable health and medicine management.* 💊
