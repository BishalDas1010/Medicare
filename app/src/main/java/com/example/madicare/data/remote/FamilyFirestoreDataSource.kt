package com.example.madicare.data.remote

import com.example.madicare.data.remote.model.FamilyInvitationFirestoreModel
import com.example.madicare.data.remote.model.FamilyProfileFirestoreModel
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FamilyFirestoreDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    suspend fun createFamily(familyId: String, familyName: String, ownerUid: String): Result<Unit> {
        return runCatching {
            val data = mapOf(
                "familyName" to familyName,
                "ownerUid" to ownerUid,
                "createdAt" to System.currentTimeMillis()
            )
            firestore.collection("families").document(familyId).set(data, SetOptions.merge()).await()
        }
    }

    suspend fun addFamilyProfile(familyId: String, profile: FamilyProfileFirestoreModel): Result<Unit> {
        return runCatching {
            firestore.collection("families")
                .document(familyId)
                .collection("profiles")
                .document(profile.profileId)
                .set(profile, SetOptions.merge())
                .await()
        }
    }

    suspend fun fetchFamilyProfiles(familyId: String): Result<List<FamilyProfileFirestoreModel>> {
        return runCatching {
            val snapshot = firestore.collection("families")
                .document(familyId)
                .collection("profiles")
                .get()
                .await()
            snapshot.toObjects(FamilyProfileFirestoreModel::class.java)
        }
    }

    suspend fun createInvitation(familyId: String, invitation: FamilyInvitationFirestoreModel): Result<Unit> {
        return runCatching {
            firestore.collection("families")
                .document(familyId)
                .collection("invitations")
                .document(invitation.invitationId)
                .set(invitation, SetOptions.merge())
                .await()
        }
    }

    suspend fun fetchInvitations(familyId: String): Result<List<FamilyInvitationFirestoreModel>> {
        return runCatching {
            val snapshot = firestore.collection("families")
                .document(familyId)
                .collection("invitations")
                .get()
                .await()
            snapshot.toObjects(FamilyInvitationFirestoreModel::class.java)
        }
    }

    suspend fun updateInvitationStatus(familyId: String, invitationId: String, status: String): Result<Unit> {
        return runCatching {
            firestore.collection("families")
                .document(familyId)
                .collection("invitations")
                .document(invitationId)
                .update("status", status)
                .await()
        }
    }

    suspend fun fetchMedicines(familyId: String, profileId: String): Result<List<com.example.madicare.data.remote.model.MedicineFirestoreModel>> {
        return runCatching {
            val snapshot = firestore.collection("families")
                .document(familyId)
                .collection("profiles")
                .document(profileId)
                .collection("medicines")
                .get()
                .await()
            snapshot.toObjects(com.example.madicare.data.remote.model.MedicineFirestoreModel::class.java)
        }
    }

    suspend fun fetchDoseLogs(familyId: String, profileId: String, medicineId: String): Result<List<com.example.madicare.data.remote.model.DoseLogFirestoreModel>> {
        return runCatching {
            val snapshot = firestore.collection("families")
                .document(familyId)
                .collection("profiles")
                .document(profileId)
                .collection("medicines")
                .document(medicineId)
                .collection("doseLogs")
                .get()
                .await()
            snapshot.toObjects(com.example.madicare.data.remote.model.DoseLogFirestoreModel::class.java)
        }
    }

    suspend fun saveDoseLog(familyId: String, profileId: String, medicineId: String, doseLog: com.example.madicare.data.remote.model.DoseLogFirestoreModel): Result<Unit> {
        return runCatching {
            firestore.collection("families")
                .document(familyId)
                .collection("profiles")
                .document(profileId)
                .collection("medicines")
                .document(medicineId)
                .collection("doseLogs")
                .document(doseLog.doseLogId)
                .set(doseLog, SetOptions.merge())
                .await()
        }
    }

    suspend fun updatePermissions(familyId: String, profileId: String, uid: String, access: com.example.madicare.data.remote.model.FamilyAccessFirestoreModel): Result<Unit> {
        return runCatching {
            firestore.collection("families")
                .document(familyId)
                .collection("profiles")
                .document(profileId)
                .collection("access")
                .document(uid)
                .set(access, SetOptions.merge())
                .await()
        }
    }

    suspend fun fetchPermissions(familyId: String, profileId: String, uid: String): Result<com.example.madicare.data.remote.model.FamilyAccessFirestoreModel?> {
        return runCatching {
            val doc = firestore.collection("families")
                .document(familyId)
                .collection("profiles")
                .document(profileId)
                .collection("access")
                .document(uid)
                .get()
                .await()
            doc.toObject(com.example.madicare.data.remote.model.FamilyAccessFirestoreModel::class.java)
        }
    }
}
