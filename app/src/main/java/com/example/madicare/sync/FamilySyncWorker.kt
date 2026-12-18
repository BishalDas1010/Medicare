package com.example.madicare.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.madicare.DATABASE.MedicareDao
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

@HiltWorker
class FamilySyncWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val dao: MedicareDao,
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): androidx.work.ListenableWorker.Result {
        return try {
            val user = auth.currentUser ?: return androidx.work.ListenableWorker.Result.success()
            val uid = user.uid

            // 1. Check if user has at least one ACCEPTED link
            val caregiverSnap = firestore.collection("links")
                .whereEqualTo("caregiverUid", uid)
                .whereEqualTo("status", "ACCEPTED")
                .get()
                .await()
            val patientSnap = firestore.collection("links")
                .whereEqualTo("patientUid", uid)
                .whereEqualTo("status", "ACCEPTED")
                .get()
                .await()

            val hasAcceptedLink = !caregiverSnap.isEmpty || !patientSnap.isEmpty

            if (!hasAcceptedLink) {
                // Stop syncing when all links are revoked
                return androidx.work.ListenableWorker.Result.success()
            }

            // 2. Sync medicines (sync only non-private fields: medicineName, dosage/strength, time, isTaken)
            // NEVER notes or other private fields.
            val medicines = dao.getAllMedicinesSync(1L)
            val userMedicinesRef = firestore.collection("users").document(uid).collection("medicines")

            for (med in medicines) {
                if (med.isDeleted) continue
                val medMap = mapOf(
                    "medicineId" to med.mediId.toString(),
                    "medicineName" to (med.medicineName ?: ""),
                    "dosage" to (med.strength ?: med.dosePerTime),
                    "time" to med.time,
                    "isTaken" to med.isTaken,
                    "updatedAt" to med.updatedAt
                )
                userMedicinesRef.document(med.mediId.toString()).set(medMap, SetOptions.merge()).await()

                // 3. Sync dose events to users/{uid}/doseEvents/{medicineId}_{scheduledTime}
                val sanitizedTime = med.time.replace(Regex("[^A-Za-z0-9]"), "_")
                val docId = "${med.mediId}_$sanitizedTime"
                val doseEventMap = mapOf(
                    "doseEventId" to docId,
                    "medicineName" to (med.medicineName ?: ""),
                    "scheduledTime" to med.time,
                    "status" to if (med.isTaken) "TAKEN" else "PENDING",
                    "takenAt" to if (med.isTaken) med.updatedAt else null,
                    "updatedAt" to med.updatedAt
                )
                firestore.collection("users").document(uid)
                    .collection("doseEvents").document(docId)
                    .set(doseEventMap, SetOptions.merge()).await()
            }

            androidx.work.ListenableWorker.Result.success()
        } catch (e: Exception) {
            androidx.work.ListenableWorker.Result.retry()
        }
    }

    companion object {
        private const val PERIODIC_WORK_NAME = "FamilySyncPeriodicWork"
        private const val ONETIME_WORK_NAME = "FamilySyncOneTimeWork"

        fun schedulePeriodic(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = PeriodicWorkRequestBuilder<FamilySyncWorker>(4, TimeUnit.HOURS)
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                PERIODIC_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun triggerImmediateSync(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = OneTimeWorkRequestBuilder<FamilySyncWorker>()
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                ONETIME_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }
}
