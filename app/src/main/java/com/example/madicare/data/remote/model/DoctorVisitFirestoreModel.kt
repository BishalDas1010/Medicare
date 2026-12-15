package com.example.madicare.data.remote.model

data class DoctorVisitFirestoreModel(
    val syncId: String = "",
    val drName: String = "",
    val specialization: String = "",
    val hospitalNameClinic: String = "",
    val drEmail: String? = null,
    val drPhoneNumber: String? = null,
    val visitDate: Long = 0L,
    val nextVisitDate: Long? = null,
    val prescriptionUri: String? = null,
    val drAddress: String? = null,
    val updatedAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false
)
