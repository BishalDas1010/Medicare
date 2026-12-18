package com.example.madicare.DATABASE

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicareDao {
    @Query("SELECT * FROM profile_details WHERE id = :userId LIMIT 1")
    fun getProfile(userId: Long): Flow<ProfileEntity?>

    @Query("SELECT * FROM profile_details WHERE id = :userId LIMIT 1")
    suspend fun getProfileSync(userId: Long): ProfileEntity?

    @Query("SELECT * FROM profile_details WHERE isDeleted = 0")
    fun getAllProfiles(): Flow<List<ProfileEntity>>

    @Query("SELECT * FROM profile_details WHERE isDeleted = 0")
    suspend fun getAllProfilesSync(): List<ProfileEntity>

    @Query("SELECT * FROM medicine_details WHERE userId = :userId AND isDeleted = 0 ORDER BY time ASC")
    fun getMedicines(userId: Long): Flow<List<medicine_details>>

    @Query("SELECT * FROM medicine_details WHERE profileId = :profileId AND isDeleted = 0 ORDER BY time ASC")
    fun getMedicinesForProfile(profileId: Long): Flow<List<medicine_details>>

    @Query("SELECT * FROM medicine_details WHERE userId = :userId")
    suspend fun getAllMedicinesSync(userId: Long): List<medicine_details>

    @Query("SELECT * FROM medicine_details WHERE syncId = :syncId LIMIT 1")
    suspend fun getMedicineBySyncId(syncId: String): medicine_details?

    @Query("SELECT * FROM medicine_details WHERE mediId = :medicineId LIMIT 1")
    suspend fun getMedicineSync(medicineId: Long): medicine_details?

    @Query("SELECT * FROM health_info WHERE userId = :userId LIMIT 1")
    fun getHealthInfo(userId: Long): Flow<HealthInfoEntity?>

    @Query("SELECT * FROM health_info WHERE userId = :userId LIMIT 1")
    suspend fun getHealthInfoSync(userId: Long): HealthInfoEntity?

    @Query("SELECT * FROM doctor_visits WHERE userId = :userId AND isDeleted = 0 ORDER BY visitDate DESC")
    fun getDoctorVisits(userId: Long): Flow<List<DoctorVisitEntity>>

    @Query("SELECT * FROM doctor_visits WHERE userId = :userId")
    suspend fun getDoctorVisitsSync(userId: Long): List<DoctorVisitEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ProfileEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicine(medicine: medicine_details): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicines(medicines: List<medicine_details>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHealthInfo(healthInfo: HealthInfoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoctorVisit(visit: DoctorVisitEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoctorVisits(visits: List<DoctorVisitEntity>)

    @Query("UPDATE Medicine_details SET isTaken = :isTaken, updatedAt = :updatedAt WHERE mediId = :medicineId")
    suspend fun updateMedicineTakenStatus(medicineId: Long, isTaken: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE Medicine_details SET remainingTablets = :remaining, updatedAt = :updatedAt WHERE mediId = :medicineId")
    suspend fun updateRemainingTablets(medicineId: Long, remaining: Int, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE Medicine_details SET isDeleted = 1, updatedAt = :updatedAt WHERE mediId = :medicineId")
    suspend fun softDeleteMedicine(medicineId: Long, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM Medicine_details WHERE mediId = :medicineId")
    suspend fun deleteMedicine(medicineId: Long)

    @Query("DELETE FROM medicine_details")
    suspend fun clearAllMedicines()

    @Query("DELETE FROM profile_details")
    suspend fun clearAllProfiles()

    @Query("DELETE FROM health_info")
    suspend fun clearAllHealthInfo()

    @Query("DELETE FROM doctor_visits")
    suspend fun clearAllDoctorVisits()

    // --- Test Results ---
    @Query("SELECT * FROM test_results WHERE isDeleted = 0")
    fun getAllTestResults(): Flow<List<TestResultEntity>>

    @Query("SELECT * FROM test_results")
    suspend fun getAllTestResultsSync(): List<TestResultEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateTestResult(result: TestResultEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTestResults(results: List<TestResultEntity>)

    @Query("DELETE FROM test_results")
    suspend fun clearTestResults()

    // --- Reminder Event Logs ---
    @Query("SELECT * FROM reminder_event_logs WHERE isDeleted = 0 ORDER BY timestamp DESC")
    fun getAllReminderEventLogs(): Flow<List<ReminderEventLogEntity>>

    @Query("SELECT * FROM reminder_event_logs")
    suspend fun getAllReminderEventLogsSync(): List<ReminderEventLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEventLog(log: ReminderEventLogEntity)

    @Query("DELETE FROM reminder_event_logs")
    suspend fun clearEventLogs()

    // --- Dose Logs ---
    @Query("SELECT * FROM dose_logs WHERE profileId = :profileId AND isDeleted = 0 ORDER BY updatedAt DESC")
    fun getDoseLogsForProfile(profileId: Long): Flow<List<DoseLogEntity>>

    @Query("SELECT * FROM dose_logs WHERE medicineId = :medicineId AND isDeleted = 0")
    fun getDoseLogsForMedicine(medicineId: Long): Flow<List<DoseLogEntity>>

    @Query("SELECT * FROM dose_logs WHERE doseLogId = :doseLogId LIMIT 1")
    suspend fun getDoseLogBySyncId(doseLogId: String): DoseLogEntity?

    @Query("SELECT * FROM dose_logs WHERE medicineId = :medicineId AND dateString = :dateString AND scheduledTime = :scheduledTime AND isDeleted = 0 LIMIT 1")
    suspend fun getDoseLogSync(medicineId: Long, dateString: String, scheduledTime: String): DoseLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoseLog(doseLog: DoseLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoseLogs(doseLogs: List<DoseLogEntity>)

    @Query("UPDATE dose_logs SET status = :status, takenAt = :takenAt, recordedBy = :recordedBy, updatedAt = :updatedAt WHERE doseLogId = :doseLogId")
    suspend fun updateDoseLogStatus(doseLogId: String, status: String, takenAt: Long?, recordedBy: String, updatedAt: Long = System.currentTimeMillis())

    // --- Health Records ---
    @Query("SELECT * FROM health_records WHERE memberId = :memberId AND isDeleted = 0 ORDER BY timestamp DESC")
    fun getHealthRecordsForMember(memberId: String): Flow<List<HealthRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHealthRecord(record: HealthRecordEntity)

    @Query("DELETE FROM health_records WHERE id = :recordId")
    suspend fun deleteHealthRecord(recordId: String)

    @Query("DELETE FROM health_records")
    suspend fun clearAllHealthRecords()
}
