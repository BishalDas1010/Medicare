package com.example.madicare.data.remote

import com.example.madicare.data.remote.model.DoctorVisitFirestoreModel
import com.example.madicare.data.remote.model.HealthInfoFirestoreModel
import com.example.madicare.data.remote.model.MedicineFirestoreModel
import com.example.madicare.data.remote.model.ProfileFirestoreModel
import com.example.madicare.data.remote.model.UserSyncMetadata
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseBackupDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    suspend fun uploadProfile(uid: String, profile: ProfileFirestoreModel): Result<Unit> {
        return runCatching {
            val docRef = firestore.collection("users")
                .document(uid)
                .collection("profile")
                .document(profile.syncId)
            docRef.set(profile, SetOptions.merge()).await()
        }
    }

    suspend fun fetchProfiles(uid: String): Result<List<ProfileFirestoreModel>> {
        return runCatching {
            val snapshot = firestore.collection("users")
                .document(uid)
                .collection("profile")
                .get()
                .await()
            snapshot.toObjects(ProfileFirestoreModel::class.java)
        }
    }

    suspend fun uploadMedicines(uid: String, medicines: List<MedicineFirestoreModel>): Result<Unit> {
        return runCatching {
            val batch = firestore.batch()
            medicines.forEach { medicine ->
                val docRef = firestore.collection("users")
                    .document(uid)
                    .collection("medicines")
                    .document(medicine.syncId)
                batch.set(docRef, medicine, SetOptions.merge())
            }
            batch.commit().await()
        }
    }

    suspend fun fetchMedicines(uid: String): Result<List<MedicineFirestoreModel>> {
        return runCatching {
            val snapshot = firestore.collection("users")
                .document(uid)
                .collection("medicines")
                .get()
                .await()
            snapshot.toObjects(MedicineFirestoreModel::class.java)
        }
    }

    suspend fun uploadHealthInfo(uid: String, healthInfo: HealthInfoFirestoreModel): Result<Unit> {
        return runCatching {
            val docRef = firestore.collection("users")
                .document(uid)
                .collection("healthInfo")
                .document(healthInfo.syncId)
            docRef.set(healthInfo, SetOptions.merge()).await()
        }
    }

    suspend fun fetchHealthInfo(uid: String): Result<List<HealthInfoFirestoreModel>> {
        return runCatching {
            val snapshot = firestore.collection("users")
                .document(uid)
                .collection("healthInfo")
                .get()
                .await()
            snapshot.toObjects(HealthInfoFirestoreModel::class.java)
        }
    }

    suspend fun uploadDoctorVisits(uid: String, visits: List<DoctorVisitFirestoreModel>): Result<Unit> {
        return runCatching {
            val batch = firestore.batch()
            visits.forEach { visit ->
                val docRef = firestore.collection("users")
                    .document(uid)
                    .collection("doctorVisits")
                    .document(visit.syncId)
                batch.set(docRef, visit, SetOptions.merge())
            }
            batch.commit().await()
        }
    }

    suspend fun fetchDoctorVisits(uid: String): Result<List<DoctorVisitFirestoreModel>> {
        return runCatching {
            val snapshot = firestore.collection("users")
                .document(uid)
                .collection("doctorVisits")
                .get()
                .await()
            snapshot.toObjects(DoctorVisitFirestoreModel::class.java)
        }
    }

    suspend fun updateSyncMetadata(uid: String, metadata: UserSyncMetadata): Result<Unit> {
        return runCatching {
            firestore.collection("users")
                .document(uid)
                .set(metadata, SetOptions.merge())
                .await()
        }
    }

    suspend fun fetchSyncMetadata(uid: String): Result<UserSyncMetadata?> {
        return runCatching {
            val doc = firestore.collection("users")
                .document(uid)
                .get()
                .await()
            if (doc.exists()) {
                doc.toObject(UserSyncMetadata::class.java)
            } else {
                null
            }
        }
    }
}
