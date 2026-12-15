package com.example.madicare.data.local

import android.content.Context
import com.example.madicare.DATABASE.DoctorVisitEntity
import com.example.madicare.DATABASE.HealthInfoEntity
import com.example.madicare.DATABASE.MedicareDao
import com.example.madicare.DATABASE.ProfileEntity
import com.example.madicare.DATABASE.medicine_details
import com.example.madicare.encryption.EncryptionManager
import com.example.madicare.encryption.mapper.toDecrypted
import com.example.madicare.encryption.mapper.toEncrypted
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalBackupDataSource @Inject constructor(
    @ApplicationContext context: Context,
    private val dao: MedicareDao,
    private val encryptionManager: EncryptionManager
) {
    private val prefs = context.getSharedPreferences("medicare_backup_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_LAST_SYNCED_AT = "last_synced_at"
        private const val KEY_AUTO_BACKUP_ENABLED = "auto_backup_enabled"
    }

    fun getLastSyncedAt(): Long {
        return prefs.getLong(KEY_LAST_SYNCED_AT, 0L)
    }

    fun setLastSyncedAt(timestamp: Long) {
        prefs.edit().putLong(KEY_LAST_SYNCED_AT, timestamp).apply()
    }

    fun isAutoBackupEnabled(): Boolean {
        return prefs.getBoolean(KEY_AUTO_BACKUP_ENABLED, true)
    }

    fun setAutoBackupEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_BACKUP_ENABLED, enabled).apply()
    }

    suspend fun getDecryptedProfile(userId: Long = 1L): ProfileEntity? {
        val rawProfile = dao.getProfileSync(userId)
        return rawProfile?.toDecrypted(encryptionManager)
    }

    suspend fun getDecryptedMedicines(userId: Long = 1L): List<medicine_details> {
        val rawList = dao.getAllMedicinesSync(userId)
        return rawList.map { it.toDecrypted(encryptionManager) }
    }

    suspend fun getDecryptedHealthInfo(userId: Long = 1L): HealthInfoEntity? {
        return dao.getHealthInfoSync(userId)
    }

    suspend fun getDecryptedDoctorVisits(userId: Long = 1L): List<DoctorVisitEntity> {
        return dao.getDoctorVisitsSync(userId)
    }

    suspend fun saveProfile(profile: ProfileEntity) {
        val encrypted = profile.toEncrypted(encryptionManager)
        dao.insertProfile(encrypted)
    }

    suspend fun saveMedicines(medicines: List<medicine_details>) {
        val encryptedList = medicines.map { it.toEncrypted(encryptionManager) }
        dao.insertMedicines(encryptedList)
    }

    suspend fun saveHealthInfo(healthInfo: HealthInfoEntity) {
        dao.insertHealthInfo(healthInfo)
    }

    suspend fun saveDoctorVisits(visits: List<DoctorVisitEntity>) {
        dao.insertDoctorVisits(visits)
    }
}
