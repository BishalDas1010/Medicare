# 💊 Madicare - Medicine Tracker & Alarm Reminder App

**Madicare** is a complete, production-grade Android application built with **Kotlin** and **Jetpack Compose**. It helps users manage daily medication schedules, receive loud full-screen alarm reminders, track remaining pill inventory, log doctor visits, monitor adherence statistics, and manage family health care—all backed by **Room Database**, **AES-256-GCM Local Encryption**, and **Hilt Dependency Injection**.

---

## 📑 Table of Contents
1. [✨ Feature Summary & File Mapping Table](#-feature-summary--file-mapping-table)
2. [🏗️ App Architecture & Complete Data Flow](#️-app-architecture--complete-data-flow)
3. [🔒 Secure Local Database Encryption (AES-256-GCM)](#-secure-local-database-encryption-aes-256-gcm)
4. [⚡ Hilt Dependency Injection Architecture](#-hilit-dependency-injection-architecture)
5. [🔔 Alarm, Broadcast & Notification System Flow](#-alarm-broadcast--notification-system-flow)
6. [🗄️ Database Architecture & Schema (Room DB)](#️-database-architecture--schema-room-db)
7. [📱 Screens & Detailed Code Component Mapping](#-screens--detailed-code-component-mapping)
8. [🛠️ Tech Stack & Libraries](#️-tech-stack--libraries)
9. [🚀 How to Build & Run the App](#-how-to-build--run-the-app)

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
| **👨‍👩‍👧 Family Care** | **Family Members** | Manage family members' medication schedules and health tracking in one unified place. | [`FamilyScreens.kt`](app/src/main/java/com/example/madicare/UI/familymemeber/addmeber/family/FamilyScreens.kt) |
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

---

## 🔒 Secure Local Database Encryption (AES-256-GCM)

Madicare implements application-level encryption to guarantee that all sensitive user data (medicine names, strengths, notes, history logs, profile names) are **stored strictly as encrypted ciphertext in Room SQLite** and decrypted only in memory when displayed to the app UI.

### 🛡️ Key Cryptographic Components
1. **[`EncryptionManager.kt`](app/src/main/java/com/example/madicare/encryption/EncryptionManager.kt)**:
   - Uses **AES-256-GCM (`AES/GCM/NoPadding`)** with 128-bit authentication tag verification.
   - **Android Keystore (Envelope Encryption)**: A hardware-backed master wrapping key (`medicare_master_wrapping_key`) secures a randomly generated 256-bit Data Encryption Key (DEK).
   - **Unique 96-bit IVs**: Generates a fresh random 12-byte initialization vector (`SecureRandom`) per encryption operation.
   - **Versioned Ciphertext**: Prefixes encrypted strings with `v1:` and encodes them in Base64.
2. **[`SecurityModule.kt`](app/src/main/java/com/example/madicare/encryption/SecurityModule.kt)**:
   - Hilt dependency injection module providing singleton `EncryptionManager` instances.
3. **Mappers & Repository (`MedicineEncryptionMapper.kt`, `ProfileEncryptionMapper.kt`, [`MedicareRepository.kt`](app/src/main/java/com/example/madicare/DATABASE/MedicareRepository.kt))**:
   - Automatically encrypts records on write (`toEncrypted()`) and decrypts them on read via reactive Kotlin `Flow` (`toDecrypted()`).
4. **Primary Key Deletion (`DAO.kt`)**:
   - Deletes database records securely by Primary Key (`mediId`) using direct SQL `@Query`, avoiding GCM randomized IV mismatch issues.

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
   - Annotated with `@Singleton` and `@Inject constructor(private val dao: MedicareDao, private val encryptionManager: EncryptionManager)`.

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

---

## 🗄️ Database Architecture & Schema (Room DB)

Madicare uses **Room Database** (`AppDatabase.kt`) with SQLite persistence, exposing data via reactive Coroutines `Flow`.

### Key Database Files:
1. **[`AppDatabase.kt`](app/src/main/java/com/example/madicare/DATABASE/AppDatabase.kt)**: Room database definition defining entities and migration strategies.
2. **[`DAO.kt`](app/src/main/java/com/example/madicare/DATABASE/DAO.kt)**: Data Access Object containing SQL queries (`@Query`, `@Insert`, `@Update`, etc.).
3. **[`database.kt`](app/src/main/java/com/example/madicare/DATABASE/database.kt)**: Contains data entity definitions (`medicine_details`, `ProfileEntity`, `HealthInfoEntity`, `DoctorVisitEntity`, etc.).
4. **[`MedicareRepository.kt`](app/src/main/java/com/example/madicare/DATABASE/MedicareRepository.kt)**: Central repository bridging DAO data sources with ViewModels and handling encryption mapping.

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

---

## 🛠️ Tech Stack & Libraries

| Library / Tool | Purpose in Madicare |
| :--- | :--- |
| **Kotlin** | 100% modern statically typed language |
| **Jetpack Compose** | Declarative native UI toolkit |
| **Material 3** | Design components, color schemes, cards, and typography |
| **Google Hilt** | Compile-time dependency injection |
| **Room Database** | Type-safe SQLite persistence with Flow support |
| **AES-256-GCM & Keystore** | Application-level local database encryption |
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
