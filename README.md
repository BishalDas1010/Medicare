# 💊 Madicare - Advanced Medicine Tracker, Alarm Reminder & Family Care App

**Madicare** is a production-grade, feature-rich Android health application built with **Kotlin**, **Jetpack Compose**, **Room Database**, **AES-256-GCM Encryption**, **Google Hilt Dependency Injection**, and **Firebase / Cloud Sync**. It provides reliable medication reminders, full-screen lock screen alarms, inventory tracking, health adherence analytics, family care monitoring, and secure local/cloud backup.

---

## 📑 Table of Contents
1. [🌟 What Madicare Does (Core Features)](#-what-madicare-does-core-features)
2. [🏗️ App Architecture & Design Patterns](#️-app-architecture--design-patterns)
3. [🔄 How Data Moves (End-to-End Data Flow)](#-how-data-moves-end-to-end-data-flow)
4. [🗄️ Database Architecture & Entity-Relationship Diagram (ERD)](#️-database-architecture--entity-relationship-diagram-erd)
5. [📁 Complete File-by-File Reference Guide](#-complete-file-by-file-reference-guide)
6. [🔒 Security & Local Database Encryption (AES-256-GCM)](#-security--local-database-encryption-aes-256-gcm)
7. [⚡ Dependency Injection (Google Hilt)](#-dependency-injection-google-hilt)
8. [🔔 Alarm, Broadcast & Notification System](#-alarm-broadcast--notification-system)
9. [☁️ Authentication & Cloud Sync (Firebase)](#️-authentication--cloud-sync-firebase)
10. [🚀 How to Build & Run](#-how-to-build--run)

---

## 🌟 What Madicare Does (Core Features)

- **Medicine Schedule & Home Dashboard**: Visualizes today's medication schedule, grouped by time of day (Morning, Afternoon, Evening, Night) with real-time status (`Taken`, `Upcoming`, `Missed`).
- **Pill Inventory & Refill Alerts**: Tracks remaining pill counts, alerts users when stocks are low, and supports quick refills.
- **Loud Full-Screen Alarm Reminders**: Triggers an insistent full-screen alarm activity over the lock screen with snooze, taken, and skip actions.
- **Adherence Reports & Analytics**: Generates visual charts and history logs tracking dose compliance over weeks and months.
- **Family Care Monitoring**: Allows linking family members to monitor their medication adherence and receive alerts.
- **Profile & Health Data**: Manages user health info (blood group, allergies, conditions) and secure authentication (Phone OTP, Email Link, Guest mode).
- **Encrypted Local Storage**: Secures all medical and personal data locally using AES-256-GCM hardware-backed encryption.

---

## 🏗️ App Architecture & Design Patterns

Madicare follows **MVVM (Model-View-ViewModel)** architecture combined with **Clean Architecture separation**, **Repository Pattern**, and **Unidirectional Data Flow (UDF)**.

```mermaid
graph TD
    UI[Jetpack Compose UI Screens] -->|User Actions & Events| VM[ViewModels]
    VM -->|StateFlow / UI State| UI
    VM -->|Fetch / Mutate Data| Repo[MedicareRepository / AuthRepository]
    Repo -->|Local Persistence| DAO[Room DAO & Encrypted Entities]
    DAO -->|SQLite DB| DB[(Room AppDatabase)]
    Repo -->|Remote Sync| Cloud[Firebase Firestore / Auth]
```

---

## 🔄 How Data Moves (End-to-End Data Flow)

### 1. Reading Data (Reactive Flow)
1. **User opens a screen** (e.g., [`Home.kt`](app/src/main/java/com/example/madicare/UI/home/Home.kt)).
2. **ViewModel** (e.g., [`HomeViewmodel.kt`](app/src/main/java/com/example/madicare/UI/home/HomeViewmodel.kt)) requests data from **Repository** (`MedicareRepository.kt`).
3. **Repository** calls **DAO** (`DAO.kt`), which executes a SQLite query on **Room Database** (`AppDatabase.kt`).
4. **DAO** returns a Kotlin `Flow<List<MedicineEntity>>`.
5. **Encryption Mappers** (`MedicineEncryptionMapper.kt`) decrypt ciphertext fields into readable domain models.
6. **ViewModel** collects the Flow, updates its internal `StateFlow<HomeUiState>`, and exposes it to the UI.
7. **Jetpack Compose** automatically recomposes when the `StateFlow` emits new data.

### 2. Writing / Modifying Data (Mutations)
1. **User interacts with UI** (e.g., adds a medicine in [`MedicineAdd.kt`](app/src/main/java/com/example/madicare/UI/Medicines/madicine_ADD/MedicineAdd.kt) or clicks "Taken").
2. **ViewModel** triggers a suspend function in the Repository.
3. **Repository** encrypts sensitive fields using `EncryptionManager.kt` (`toEncrypted()`).
4. **DAO** inserts or updates the record in Room DB.
5. SQLite persists the encrypted data. Any active `Flow` observers instantly receive the updated data and propagate it back up to the UI.

---

## 🗄️ Database Architecture & Entity-Relationship Diagram (ERD)

Madicare uses **Room Database** (`AppDatabase.kt`, Version 7) with SQLite persistence. It defines 7 core entities managing profiles, medications, dose tracking logs, health info, doctor visits, test results, and alarm event logs.

### 📊 Entity-Relationship Diagram (ERD)

```mermaid
erDiagram
    ProfileEntity {
        Long id PK "Auto-increment ID"
        String person_Frist_nameval "Encrypted First Name"
        String person_Last_name "Encrypted Last Name"
        String phoneNumber "Phone Number"
        String emailaddress "Email Address"
        String bloodGroup "Blood Group"
        String date_ofbrith "Date of Birth"
        String allergies "Allergies"
        String health_conditon "Health Conditions"
        String profileType "DEPENDENT or INDEPENDENT"
        String linkedUid "Linked User UID"
        String familyId "Family Group ID"
        String syncId "UUID for Cloud Sync"
    }

    medicine_details {
        Long mediId PK "Auto-increment Medicine ID"
        Long userId "User ID reference"
        Long profileId FK "Profile ID reference"
        String medicineName "Encrypted Medicine Name"
        String strength "Encrypted Strength"
        String dosageForm "Tablet, Capsule, Syrup, etc."
        Int totalTabletsInPack "Total pack count"
        Int remainingTablets "Remaining pill count"
        String dosePerTime "Dose amount"
        Int timesPerDay "Frequency per day"
        String time "Scheduled time"
        String doseTimesJson "JSON array of times"
        Long pillColorHex "UI Color representation"
        String startDate "Treatment start date"
        String endDate "Treatment end date"
        String notes "Encrypted Notes"
        Boolean isTaken "Status flag"
        String syncId "UUID for Cloud Sync"
    }

    DoseLogEntity {
        Long id PK "Auto-increment ID"
        String doseLogId "UUID"
        Long medicineId FK "Medicine ID reference"
        Long profileId FK "Profile ID reference"
        String scheduledTime "Scheduled time string"
        String status "TAKEN, PENDING, MISSED, SKIPPED"
        Long takenAt "Timestamp when taken"
        String recordedBy "User/Family member who recorded"
        String syncId "UUID for Cloud Sync"
    }

    HealthInfoEntity {
        Long userId PK "User ID reference"
        String bloodGroup "Blood Group"
        String height "Height"
        String weight "Weight"
        String knownAllergies "Allergies list"
        String existingMedicineCondition "Medical conditions"
        String syncId "UUID for Cloud Sync"
    }

    DoctorVisitEntity {
        Long visitId PK "Auto-increment Visit ID"
        Long userId "User ID reference"
        String drName "Doctor Name"
        String specialization "Specialization"
        String hospitalNameClinic "Clinic/Hospital Name"
        Long visitDate "Visit Timestamp"
        Long nextVisitDate "Next Visit Timestamp"
        String syncId "UUID for Cloud Sync"
    }

    TestResultEntity {
        String testId PK "Test ID"
        String testName "Test Name"
        String status "NOT_TESTED, RUNNING, PASSED, FAILED"
        Long executionTime "Execution timestamp"
        String errorMessage "Error message if failed"
    }

    ReminderEventLogEntity {
        Long id PK "Auto-increment ID"
        Long timestamp "Event Timestamp"
        String eventType "Event Type"
        String details "Details log"
        Boolean isSuccess "Success flag"
    }

    ProfileEntity ||--o{ medicine_details : "owns / has"
    ProfileEntity ||--o{ DoseLogEntity : "logs doses for"
    medicine_details ||--o{ DoseLogEntity : "generates logs"
    ProfileEntity ||--o| HealthInfoEntity : "has health profile"
    ProfileEntity ||--o{ DoctorVisitEntity : "visits doctors"
```

### 📋 Database Tables Summary
1. **`Profile_details` (`ProfileEntity`)**: Stores user/family member profiles, contact info, encrypted personal details, and family sharing metadata (`familyId`, `linkedUid`).
2. **`Medicine_details` (`medicine_details`)**: Stores medication schedules, dosage instructions, pill inventory counts (`remainingTablets`), color themes, and schedule JSON strings. Indexed by `userId`, `profileId`, and `syncId`.
3. **`dose_logs` (`DoseLogEntity`)**: Tracks history of individual doses (Taken, Pending, Missed, Skipped) linked to specific medicines and profiles.
4. **`health_info` (`HealthInfoEntity`)**: Stores vital health attributes (blood group, height, weight, allergies, medical conditions) per user.
5. **`doctor_visits` (`DoctorVisitEntity`)**: Logs doctor appointments, specializations, hospital details, and prescription references.
6. **`test_results` (`TestResultEntity`)**: Diagnostic and test run results.
7. **`reminder_event_logs` (`ReminderEventLogEntity`)**: Audit logs for alarm broadcasts, scheduling success/failure, and system events.

---

## 📁 Complete File-by-File Reference Guide

Here is the exhaustive mapping of every package and file in Madicare, explaining what each file is used for and its role in the application.

### 📦 Root & Core Setup
- [`MainActivity.kt`](app/src/main/java/com/example/madicare/MainActivity.kt): The single entry point Activity for the app; sets up content view, Hilt entry point, and edge-to-edge window decoration.
- [`MadicareApplication.kt`](app/src/main/java/com/example/madicare/MadicareApplication.kt): The `@HiltAndroidApp` application class initializing global dependencies and app-level configurations.

### 🗄️ Database & Persistence (`com.example.madicare.DATABASE`)
- [`AppDatabase.kt`](app/src/main/java/com/example/madicare/DATABASE/AppDatabase.kt): Room database abstract class defining entities, version, and database configuration.
- [`DAO.kt`](app/src/main/java/com/example/madicare/DATABASE/DAO.kt): Data Access Object containing all SQL queries (`@Query`, `@Insert`, `@Update`, `@Delete`) for medicines, doses, profiles, and health records.
- [`DoseLogEntity.kt`](app/src/main/java/com/example/madicare/DATABASE/DoseLogEntity.kt): Entity representing individual dose execution logs (Taken, Missed, Snoozed).
- [`database.kt`](app/src/main/java/com/example/madicare/DATABASE/database.kt): Contains additional database entity data classes (`medicine_details`, `ProfileEntity`, `HealthInfoEntity`, `DoctorVisitEntity`).
- [`MedicareRepository.kt`](app/src/main/java/com/example/madicare/DATABASE/MedicareRepository.kt): Central repository class acting as a single source of truth between Room DAO, encryption mappers, and ViewModels.
- [`DatabaseModule.kt`](app/src/main/java/com/example/madicare/DATABASE/HiltModules/DatabaseModule.kt): Hilt module providing singleton instances of `AppDatabase` and `DAO`.

### 🔒 Encryption & Security (`com.example.madicare.encryption`)
- [`EncryptionManager.kt`](app/src/main/java/com/example/madicare/encryption/EncryptionManager.kt): Core cryptographic engine implementing **AES-256-GCM** encryption and Android Keystore master wrapping keys.
- [`SecurityModule.kt`](app/src/main/java/com/example/madicare/encryption/SecurityModule.kt): Hilt module providing `EncryptionManager`.
- [`MedicineEncryptionMapper.kt`](app/src/main/java/com/example/madicare/encryption/mapper/MedicineEncryptionMapper.kt): Extension functions mapping raw medicine entities to/from encrypted database models.
- [`ProfileEncryptionMapper.kt`](app/src/main/java/com/example/madicare/encryption/mapper/ProfileEncryptionMapper.kt): Extension functions for encrypting/decrypting profile records.

### 🧭 Navigation (`com.example.madicare.Navigation`)
- [`MainScreen.kt`](app/src/main/java/com/example/madicare/Navigation/MainScreen.kt): Main navigation host setting up Jetpack Navigation Compose graphs across tabs.
- [`bottombar.kt`](app/src/main/java/com/example/madicare/Navigation/bottombar.kt): Bottom navigation bar UI component for switching between Home, Medicines, Reports, Family, and Settings.

### 📱 UI Screens & ViewModels (`com.example.madicare.UI`)
#### Home (`UI/home`)
- [`Home.kt`](app/src/main/java/com/example/madicare/UI/home/Home.kt): Dashboard screen showing daily schedule, weekly calendar, and dose status.
- [`HomeViewmodel.kt`](app/src/main/java/com/example/madicare/UI/home/HomeViewmodel.kt): ViewModel managing dashboard state, date selection, and dose marking.

#### Medicines (`UI/Medicines`)
- [`Mymedicine.kt`](app/src/main/java/com/example/madicare/UI/Medicines/Mymedicine.kt): Screen listing all stored medicines with status filters and search.
- [`MedicineViewmodel.kt`](app/src/main/java/com/example/madicare/UI/Medicines/MedicineViewmodel.kt): ViewModel handling medicine list filtering and deletion.
- [`MedicineAdd.kt`](app/src/main/java/com/example/madicare/UI/Medicines/madicine_ADD/MedicineAdd.kt): Comprehensive form screen for adding or editing medicines (name, dosage, frequency, times, pill count).
- [`MedicineViewmodel.kt`](app/src/main/java/com/example/madicare/UI/Medicines/madicine_ADD/MedicineViewmodel.kt): ViewModel managing medicine creation and form state validation.

#### Medicine Details (`UI/MedicineDetails`)
- [`MedicineDetailsScreen.kt`](app/src/main/java/com/example/madicare/UI/MedicineDetails/MedicineDetailsScreen.kt): Detailed view of a specific medicine showing inventory progress and history.
- [`MedicineDetailsViewModel.kt`](app/src/main/java/com/example/madicare/UI/MedicineDetails/MedicineDetailsViewModel.kt): ViewModel fetching specific medicine details and handling edits/deletions.

#### Alarm & Notifications (`UI/alarm` & `notification`)
- [`AlarmActivity.kt`](app/src/main/java/com/example/madicare/UI/alarm/AlarmActivity.kt): Full-screen activity triggered over lock screen when a medicine alarm goes off.
- [`AlarmScreen.kt`](app/src/main/java/com/example/madicare/UI/alarm/AlarmScreen.kt): Composable UI for the alarm alert showing medicine name and action buttons.
- [`MedicineAlarmReceiver.kt`](app/src/main/java/com/example/madicare/notification/MedicineAlarmReceiver.kt): BroadcastReceiver handling incoming alarm triggers from AlarmManager.
- [`MedicineAlarmScheduler.kt`](app/src/main/java/com/example/madicare/notification/MedicineAlarmScheduler.kt): Scheduler utility registering precise exact alarms with `AlarmManager`.
- [`NotificationHelper.kt`](app/src/main/java/com/example/madicare/notification/NotificationHelper.kt): Utility managing notification channels, high-priority notifications, and full-screen intents.

#### Reports & Analytics (`UI/report`)
- [`Reportscreen.kt`](app/src/main/java/com/example/madicare/UI/report/Reportscreen.kt): Adherence report screen showing compliance graphs and statistics.
- [`ReportViewModel.kt`](app/src/main/java/com/example/madicare/UI/report/ReportViewModel.kt): ViewModel calculating adherence percentages and history logs.

#### Family Care (`UI/familymemeber`)
- [`FamilyScreens.kt`](app/src/main/java/com/example/madicare/UI/familymemeber/addmeber/family/FamilyScreens.kt): Screens for managing family members and monitoring their medication tracking.
- [`FamilyViewModel.kt`](app/src/main/java/com/example/madicare/UI/familymemeber/addmeber/family/FamilyViewModel.kt), [`FamilyCareViewModel.kt`](app/src/main/java/com/example/madicare/UI/familymemeber/addmeber/family/FamilyCareViewModel.kt), [`FamilyMedicineViewModel.kt`](app/src/main/java/com/example/madicare/UI/familymemeber/addmeber/family/FamilyMedicineViewModel.kt): ViewModels handling family linking and synced schedules.
- [`InviteFamilyMemberScreen.kt`](app/src/main/java/com/example/madicare/UI/familymemeber/addmeber/family/InviteFamilyMemberScreen.kt): UI for inviting family members via codes or links.

#### Reminder Diagnostics (`UI/ReminderTest`)
- [`ReminderTestScreen.kt`](app/src/main/java/com/example/madicare/UI/ReminderTest/ReminderTestScreen.kt): Diagnostic hub for testing alarms, notifications, and viewing live logs.
- [`ReminderTestViewModel.kt`](app/src/main/java/com/example/madicare/UI/ReminderTest/ReminderTestViewModel.kt): ViewModel orchestrating alarm test routines.

#### Settings & Profile (`Setting/settings`)
- [`SettingsScreen.kt`](app/src/main/java/com/example/madicare/Setting/settings/SettingsScreen.kt): Main settings hub (notifications, app lock, backup, permissions).
- [`SettingsViewModel.kt`](app/src/main/java/com/example/madicare/Setting/settings/SettingsViewModel.kt): ViewModel for global settings preferences.
- [`MyProfile.kt`](app/src/main/java/com/example/madicare/Setting/settings/Profile/MyProfile.kt): User profile screen (personal info, medical details).
- [`ProfileViewModel.kt`](app/src/main/java/com/example/madicare/Setting/settings/Profile/ProfileViewModel.kt): ViewModel managing profile updates.
- [`AppLockScreen.kt`](app/src/main/java/com/example/madicare/Setting/settings/Onapplock/AppLockScreen.kt), [`AppLockManager.kt`](app/src/main/java/com/example/madicare/Setting/settings/Onapplock/AppLockManager.kt), [`AppLockViewModel.kt`](app/src/main/java/com/example/madicare/Setting/settings/Onapplock/AppLockViewModel.kt): App lock security features (PIN/biometrics).
- [`backUpandSync.kt`](app/src/main/java/com/example/madicare/Setting/settings/backupAndSync/backUpandSync.kt), [`BackupSyncViewModel.kt`](app/src/main/java/com/example/madicare/Setting/settings/backupAndSync/BackupSyncViewModel.kt): Cloud backup and sync controllers.
- [`SystemReminderPermission.kt`](app/src/main/java/com/example/madicare/Setting/settings/systempermision/SystemReminderPermission.kt): Helper managing exact alarm and notification runtime permissions.

#### Authentication & Onboarding (`auth` & `UI/ONbording2`)
- [`loginScreen.kt`](app/src/main/java/com/example/madicare/UI/loginScreen.kt): Login screen supporting Phone OTP, Email Link, and Guest mode.
- [`AuthViewModel.kt`](app/src/main/java/com/example/madicare/auth/presentation/AuthViewModel.kt): ViewModel handling authentication state and Firebase Auth calls.
- [`AuthRepositoryImpl.kt`](app/src/main/java/com/example/madicare/auth/data/AuthRepositoryImpl.kt): Repository communicating with Firebase Auth and Firestore.
- [`OnboardingScreen.kt`](app/src/main/java/com/example/madicare/UI/ONbording2/OnboardingScreen.kt), [`Onbordingscren.kt`](file:///home/vishal/Android_projects/Madicare/app/src/main/java/com/example/madicare/UI/Onbordingscreen/Onbordingscren.kt): Welcome introduction carousel screens.

---

## 🔒 Security & Local Database Encryption (AES-256-GCM)

Madicare ensures high privacy standards by encrypting all sensitive user data locally:
- **Algorithm**: `AES/GCM/NoPadding` (256-bit key).
- **Master Key**: Hardware-backed Android Keystore system.
- **Implementation**: Handled transparently via [`EncryptionManager.kt`](app/src/main/java/com/example/madicare/encryption/EncryptionManager.kt) and domain mappers before persisting into Room SQLite.

---

## ⚡ Dependency Injection (Google Hilt)

Madicare uses Hilt for clean dependency management:
- **Application Container**: [`MadicareApplication.kt`](app/src/main/java/com/example/madicare/MadicareApplication.kt) (`@HiltAndroidApp`).
- **Database & DAO Providers**: [`DatabaseModule.kt`](file:///home/vishal/Android_projects/Madicare/app/src/main/java/com/example/madicare/DATABASE/HiltModules/DatabaseModule.kt).
- **Security Provider**: [`SecurityModule.kt`](app/src/main/java/com/example/madicare/encryption/SecurityModule.kt).
- **ViewModels**: Injected via `@HiltViewModel`.

---

## 🔔 Alarm, Broadcast & Notification System

1. **Scheduling**: [`MedicineAlarmScheduler.kt`](app/src/main/java/com/example/madicare/notification/MedicineAlarmScheduler.kt) sets exact alarms using Android's `AlarmManager.setAlarmClock()`.
2. **Receiving**: [`MedicineAlarmReceiver.kt`](app/src/main/java/com/example/madicare/notification/MedicineAlarmReceiver.kt) catches the broadcast at the scheduled time.
3. **Alerting**: [`NotificationHelper.kt`](app/src/main/java/com/example/madicare/notification/NotificationHelper.kt) builds high-priority heads-up notifications and launches [`AlarmActivity.kt`](app/src/main/java/com/example/madicare/UI/alarm/AlarmActivity.kt) full-screen over the lock screen with audio playback.

---

## ☁️ Authentication & Cloud Sync (Firebase)

- **Firebase Auth**: Supports secure phone authentication and email link authentication.
- **Cloud Firestore**: Stores backup sync models (`FamilyFirestoreDataSource.kt`, `FirebaseBackupDataSource.kt`) for cross-device synchronization when signed in.

---

## 🚀 How to Build & Run

1. Open **Android Studio**.
2. Select **File > Open** and point to `/home/vishal/Android_projects/Madicare`.
3. Sync Gradle.
4. Click **Run (▶️)** to launch on an emulator or physical device.

---
*Developed with ❤️ for reliable health and medicine management.* 💊
