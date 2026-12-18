package com.example.madicare.DATABASE

import android.content.Context
import com.example.madicare.Data.StartupPreferencesHelper
import com.example.madicare.encryption.EncryptionManager
import com.example.madicare.encryption.mapper.toDecrypted
import com.example.madicare.encryption.mapper.toEncrypted
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MedicareRepository @Inject constructor(
    private val dao: MedicareDao,
    private val encryptionManager: EncryptionManager
) {
    private val currentUserId = 1L // Hardcoded for now

    init {
        CoroutineScope(Dispatchers.IO).launch {
            val existing = dao.getProfile(currentUserId).firstOrNull()
            if (existing == null) {
                dao.insertProfile(
                    ProfileEntity(
                        id = currentUserId,
                        person_Frist_nameval = "user frist name",
                        person_Last_name = "last name",
                        emailaddress = "@example.com",
                        profile_photo = com.example.madicare.R.drawable.user,
                        phoneNumber = ""
                    ).toEncrypted(encryptionManager)
                )
            }
        }
    }

    val userProfile: Flow<ProfileEntity?> = dao.getProfile(currentUserId)
        .map { profile -> profile?.toDecrypted(encryptionManager) }

    val medicines: Flow<List<medicine_details>> = dao.getMedicines(currentUserId)
        .map { list -> list.map { it.toDecrypted(encryptionManager) } }

    // WHY: We pass the ID to efficiently update just the 'isTaken' column in the database and decrement remaining tablets.
    suspend fun markMedicineAsTaken(medicineId: Long) {
        val med = dao.getMedicineSync(medicineId)
        if (med != null && !med.isTaken) {
            val amountToSubtract = if (med.takeAmount > 0) med.takeAmount else 1
            val newRemaining = (med.remainingTablets - amountToSubtract).coerceAtLeast(0)
            dao.updateRemainingTablets(medicineId, newRemaining)
        }
        dao.updateMedicineTakenStatus(medicineId = medicineId, isTaken = true)
    }

    suspend fun updateRemainingTablets(medicineId: Long, remaining: Int) {
        dao.updateRemainingTablets(medicineId, remaining)
    }

    suspend fun insertMedicine(medicine: medicine_details): Long {
        // Ensure default profile exists to satisfy foreign key constraint
        val existingProfile = dao.getProfile(currentUserId).firstOrNull()
        if (existingProfile == null) {
            dao.insertProfile(
                ProfileEntity(
                    id = currentUserId,
                    person_Frist_nameval = "User",
                    person_Last_name = "",
                    phoneNumber = "",
                    emailaddress = ""
                ).toEncrypted(encryptionManager)
            )
        }
        val encryptedMedicine = medicine.toEncrypted(encryptionManager)
        return dao.insertMedicine(encryptedMedicine)
    }

    suspend fun deleteMedicine(medicine: medicine_details) {
        dao.deleteMedicine(medicine.mediId)
    }

    suspend fun clearAllAppData(context: Context) {
        dao.clearAllMedicines()
        dao.clearAllProfiles()
        dao.clearAllHealthInfo()
        dao.clearAllDoctorVisits()
        dao.clearTestResults()
        dao.clearEventLogs()
        dao.clearAllHealthRecords()

        context.getSharedPreferences("medicare_secure_prefs", Context.MODE_PRIVATE).edit().clear().apply()
        context.getSharedPreferences("app_lock_prefs", Context.MODE_PRIVATE).edit().clear().apply()
        StartupPreferencesHelper(context).resetAll()
    }

    // --- Testing & Encryption Verification ---
    suspend fun insertProfile(profile: ProfileEntity) {
        dao.insertProfile(profile.toEncrypted(encryptionManager))
    }

    suspend fun insertHealthInfo(healthInfo: HealthInfoEntity) {
        dao.insertHealthInfo(healthInfo)
    }

    // --- Test Results ---
    val testResults: Flow<List<TestResultEntity>> = dao.getAllTestResults()
    val eventLogs: Flow<List<ReminderEventLogEntity>> = dao.getAllReminderEventLogs()

    suspend fun saveTestResult(testId: String, testName: String, status: String, executionTime: Long, errorMessage: String? = null) {
        dao.insertOrUpdateTestResult(
            TestResultEntity(
                testId = testId,
                testName = testName,
                status = status,
                executionTime = executionTime,
                errorMessage = errorMessage
            )
        )
    }

    suspend fun logEvent(eventType: String, details: String, isSuccess: Boolean = true) {
        dao.insertEventLog(
            ReminderEventLogEntity(
                timestamp = System.currentTimeMillis(),
                eventType = eventType,
                details = details,
                isSuccess = isSuccess
            )
        )
    }

    suspend fun clearTestResultsAndLogs() {
        dao.clearTestResults()
        dao.clearEventLogs()
    }

    suspend fun updateMedicineTaken(medicineId: Long, isTaken: Boolean) {
        val med = dao.getMedicineSync(medicineId)
        if (med != null) {
            if (isTaken && !med.isTaken) {
                val amountToSubtract = if (med.takeAmount > 0) med.takeAmount else 1
                val newRemaining = (med.remainingTablets - amountToSubtract).coerceAtLeast(0)
                dao.updateRemainingTablets(medicineId, newRemaining)
            } else if (!isTaken && med.isTaken) {
                val amountToAdd = if (med.takeAmount > 0) med.takeAmount else 1
                val newRemaining = med.remainingTablets + amountToAdd
                dao.updateRemainingTablets(medicineId, newRemaining)
            }
        }
        dao.updateMedicineTakenStatus(medicineId, isTaken)
    }

    fun getDoseLogsForProfile(): Flow<List<DoseLogEntity>> = dao.getDoseLogsForProfile(currentUserId)

    suspend fun markDoseTaken(medicineId: Long, dateString: String, scheduledTime: String) {
        val existing = dao.getDoseLogSync(medicineId, dateString, scheduledTime)
        val now = System.currentTimeMillis()
        val wasTaken = existing?.status == "TAKEN"

        if (existing != null) {
            dao.updateDoseLogStatus(existing.doseLogId, "TAKEN", now, "User")
        } else {
            val newLog = DoseLogEntity(
                medicineId = medicineId,
                profileId = currentUserId,
                dateString = dateString,
                scheduledTime = scheduledTime,
                status = "TAKEN",
                takenAt = now,
                recordedBy = "User"
            )
            dao.insertDoseLog(newLog)
        }

        if (!wasTaken) {
            val med = dao.getMedicineSync(medicineId)
            if (med != null) {
                val amountToSubtract = if (med.takeAmount > 0) med.takeAmount else 1
                val newRemaining = (med.remainingTablets - amountToSubtract).coerceAtLeast(0)
                dao.updateRemainingTablets(medicineId, newRemaining)
                dao.updateMedicineTakenStatus(medicineId, isTaken = true)
            }
        }
    }
}
