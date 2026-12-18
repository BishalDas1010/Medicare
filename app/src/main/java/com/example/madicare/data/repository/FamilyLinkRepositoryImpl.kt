package com.example.madicare.data.repository

import android.content.Context
import com.example.madicare.DATABASE.medicine_details
import com.example.madicare.data.model.DoseEvent
import com.example.madicare.data.model.FamilyInvite
import com.example.madicare.data.model.FamilyLink
import com.example.madicare.domain.repository.FamilyLinkRepository
import com.example.madicare.sync.FamilySyncWorker
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.security.SecureRandom
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FamilyLinkRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : FamilyLinkRepository {

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    override suspend fun createInviteCode(nickname: String): Result<String> {
        return runCatching {
            val user = auth.currentUser ?: throw IllegalStateException("User not signed in")
            val email = user.email?.trim()?.lowercase() ?: (user.uid + "@madicare.local")

            val secureRandom = SecureRandom()
            val code = (100000 + secureRandom.nextInt(900000)).toString()

            val rawKey = "$email:$code"
            val inviteId = sha256(rawKey)
            val expiresAt = System.currentTimeMillis() + (15 * 60 * 1000L) // 15 minutes

            val invite = FamilyInvite(
                inviteId = inviteId,
                caregiverUid = user.uid,
                patientUid = "",
                nickname = nickname,
                email = email,
                codeHash = inviteId,
                expiresAt = expiresAt,
                status = "PENDING"
            )

            firestore.collection("invites").document(inviteId).set(invite).await()
            code
        }
    }

    override suspend fun findInvite(email: String, code: String): Result<FamilyInvite?> {
        return runCatching {
            val user = auth.currentUser ?: throw IllegalStateException("User not signed in")
            val normalizedEmail = email.trim().lowercase()
            val inviteId = sha256("$normalizedEmail:$code")

            val doc = firestore.collection("invites").document(inviteId).get().await()
            if (!doc.exists()) return@runCatching null

            val invite = doc.toObject(FamilyInvite::class.java) ?: return@runCatching null

            if (invite.status != "PENDING") return@runCatching null
            if (System.currentTimeMillis() > invite.expiresAt) return@runCatching null
            if (invite.caregiverUid == user.uid) {
                throw IllegalStateException("You cannot accept your own invite.")
            }

            invite
        }
    }

    override suspend fun acceptInvite(inviteId: String): Result<Unit> {
        return runCatching {
            val user = auth.currentUser ?: throw IllegalStateException("User not signed in")
            val patientUid = user.uid

            val inviteDocRef = firestore.collection("invites").document(inviteId)
            val inviteDoc = inviteDocRef.get().await()
            val invite = inviteDoc.toObject(FamilyInvite::class.java)
                ?: throw IllegalStateException("Invite not found")

            val caregiverUid = invite.caregiverUid
            val linkId = "${caregiverUid}_${patientUid}"
            val linkDocRef = firestore.collection("links").document(linkId)

            val link = FamilyLink(
                caregiverUid = caregiverUid,
                patientUid = patientUid,
                nickname = invite.nickname,
                status = "ACCEPTED",
                createdAt = System.currentTimeMillis()
            )

            firestore.runBatch { batch ->
                batch.update(inviteDocRef, mapOf("status" to "ACCEPTED", "patientUid" to patientUid))
                batch.set(linkDocRef, link)
            }.await()

            FamilySyncWorker.triggerImmediateSync(context)
        }
    }

    override suspend fun revokeAccess(caregiverUid: String): Result<Unit> {
        return runCatching {
            val user = auth.currentUser ?: throw IllegalStateException("User not signed in")
            val patientUid = user.uid
            val linkId = "${caregiverUid}_${patientUid}"
            firestore.collection("links").document(linkId).update("status", "REVOKED").await()
            FamilySyncWorker.triggerImmediateSync(context)
        }
    }

    override suspend fun removeFamilyMember(patientUid: String): Result<Unit> {
        return runCatching {
            val user = auth.currentUser ?: throw IllegalStateException("User not signed in")
            val caregiverUid = user.uid
            val linkId = "${caregiverUid}_${patientUid}"
            firestore.collection("links").document(linkId).delete().await()
            FamilySyncWorker.triggerImmediateSync(context)
        }
    }

    override fun observeFamilyMembers(): Flow<List<FamilyLink>> = callbackFlow {
        val user = auth.currentUser
        if (user == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val uid = user.uid
        var caregiverLinks = emptyList<FamilyLink>()
        var patientLinks = emptyList<FamilyLink>()

        fun updateAndEmit() {
            val combined = (caregiverLinks + patientLinks)
                .distinctBy { "${it.caregiverUid}_${it.patientUid}" }
                .filter { it.status == "ACCEPTED" }
            trySend(combined)
        }

        val listener1 = firestore.collection("links")
            .whereEqualTo("caregiverUid", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    caregiverLinks = snapshot.toObjects(FamilyLink::class.java)
                    updateAndEmit()
                }
            }

        val listener2 = firestore.collection("links")
            .whereEqualTo("patientUid", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    patientLinks = snapshot.toObjects(FamilyLink::class.java)
                    updateAndEmit()
                }
            }

        awaitClose {
            listener1.remove()
            listener2.remove()
        }
    }

    override fun observeDoseEvents(patientUid: String, range: Long): Flow<List<DoseEvent>> = callbackFlow {
        val listener = firestore.collection("users")
            .document(patientUid)
            .collection("doseEvents")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val events = snapshot.toObjects(DoseEvent::class.java)
                    trySend(events)
                }
            }

        awaitClose { listener.remove() }
    }

    override fun getMedicines(patientUid: String): Flow<List<medicine_details>> = callbackFlow {
        val listener = firestore.collection("users")
            .document(patientUid)
            .collection("medicines")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val meds = snapshot.toObjects(medicine_details::class.java)
                    trySend(meds)
                }
            }

        awaitClose { listener.remove() }
    }
}
