package com.example.madicare.data.remote.model

data class HealthInfoFirestoreModel(
    val syncId: String = "",
    val bloodGroup: String? = null,
    val height: String? = null,
    val weight: String? = null,
    val knownAllergies: String? = null,
    val existingMedicineCondition: String? = null,
    val updatedAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false
)
