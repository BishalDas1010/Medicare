package com.example.madicare.data.remote.model

import com.example.madicare.DATABASE.DoctorVisitEntity
import com.example.madicare.DATABASE.HealthInfoEntity
import com.example.madicare.DATABASE.ProfileEntity
import com.example.madicare.DATABASE.medicine_details
import java.util.UUID

fun ProfileEntity.toFirestoreModel(): ProfileFirestoreModel {
    return ProfileFirestoreModel(
        syncId = syncId.ifBlank { UUID.randomUUID().toString() },
        firstName = person_Frist_nameval,
        lastName = person_Last_name,
        gender = gender,
        phoneNumber = phoneNumber,
        emailAddress = emailaddress,
        bloodGroup = bloodGroup,
        dateOfBirth = date_ofbrith,
        allergies = allergies,
        healthCondition = health_conditon,
        emergencyNumber = emergencyNumber,
        profilePhotoUrl = profilePhotoUrl,
        updatedAt = updatedAt,
        isDeleted = isDeleted
    )
}

fun ProfileFirestoreModel.toLocalEntity(userId: Long = 1L): ProfileEntity {
    return ProfileEntity(
        id = userId,
        person_Frist_nameval = firstName,
        person_Last_name = lastName,
        gender = gender,
        phoneNumber = phoneNumber,
        emailaddress = emailAddress,
        bloodGroup = bloodGroup,
        date_ofbrith = dateOfBirth,
        allergies = allergies,
        health_conditon = healthCondition,
        emergencyNumber = emergencyNumber,
        profilePhotoUrl = profilePhotoUrl,
        syncId = syncId.ifBlank { UUID.randomUUID().toString() },
        updatedAt = updatedAt,
        isDeleted = isDeleted
    )
}

fun medicine_details.toFirestoreModel(): MedicineFirestoreModel {
    return MedicineFirestoreModel(
        syncId = syncId.ifBlank { UUID.randomUUID().toString() },
        medicineName = medicineName,
        strength = strength,
        dosageForm = dosageForm,
        totalTabletsInPack = totalTabletsInPack,
        remainingTablets = remainingTablets,
        quantityUnit = quantityUnit,
        dosePerTime = dosePerTime,
        takeAmount = takeAmount,
        timesPerDay = timesPerDay,
        howOften = howOften,
        selectedDays = selectedDays,
        time = time,
        doseTimesJson = doseTimesJson,
        bottleColorIndex = bottleColorIndex,
        pillColorHex = pillColorHex,
        treatmentDurationOption = treatmentDurationOption,
        startDate = startDate,
        endDate = endDate,
        notes = notes,
        isTaken = isTaken,
        historyLogsJson = historyLogsJson,
        updatedAt = updatedAt,
        isDeleted = isDeleted
    )
}

fun MedicineFirestoreModel.toLocalEntity(userId: Long = 1L, existingMediId: Long = 0L): medicine_details {
    return medicine_details(
        mediId = existingMediId,
        userId = userId,
        medicineName = medicineName,
        strength = strength,
        dosageForm = dosageForm,
        totalTabletsInPack = totalTabletsInPack,
        remainingTablets = remainingTablets,
        quantityUnit = quantityUnit,
        dosePerTime = dosePerTime,
        takeAmount = takeAmount,
        timesPerDay = timesPerDay,
        howOften = howOften,
        selectedDays = selectedDays,
        time = time,
        doseTimesJson = doseTimesJson,
        bottleColorIndex = bottleColorIndex,
        pillColorHex = pillColorHex,
        treatmentDurationOption = treatmentDurationOption,
        startDate = startDate,
        endDate = endDate,
        notes = notes,
        isTaken = isTaken,
        historyLogsJson = historyLogsJson,
        syncId = syncId.ifBlank { UUID.randomUUID().toString() },
        updatedAt = updatedAt,
        isDeleted = isDeleted
    )
}

fun HealthInfoEntity.toFirestoreModel(): HealthInfoFirestoreModel {
    return HealthInfoFirestoreModel(
        syncId = syncId.ifBlank { UUID.randomUUID().toString() },
        bloodGroup = bloodGroup,
        height = height,
        weight = weight,
        knownAllergies = knownAllergies,
        existingMedicineCondition = existingMedicineCondition,
        updatedAt = updatedAt,
        isDeleted = isDeleted
    )
}

fun HealthInfoFirestoreModel.toLocalEntity(userId: Long = 1L): HealthInfoEntity {
    return HealthInfoEntity(
        userId = userId,
        bloodGroup = bloodGroup,
        height = height,
        weight = weight,
        knownAllergies = knownAllergies,
        existingMedicineCondition = existingMedicineCondition,
        syncId = syncId.ifBlank { UUID.randomUUID().toString() },
        updatedAt = updatedAt,
        isDeleted = isDeleted
    )
}

fun DoctorVisitEntity.toFirestoreModel(): DoctorVisitFirestoreModel {
    return DoctorVisitFirestoreModel(
        syncId = syncId.ifBlank { UUID.randomUUID().toString() },
        drName = drName,
        specialization = specialization,
        hospitalNameClinic = hospitalNameClinic,
        drEmail = drEmail,
        drPhoneNumber = drPhoneNumber,
        visitDate = visitDate,
        nextVisitDate = nextVisitDate,
        prescriptionUri = prescriptionUri,
        drAddress = drAddress,
        updatedAt = updatedAt,
        isDeleted = isDeleted
    )
}

fun DoctorVisitFirestoreModel.toLocalEntity(userId: Long = 1L, existingVisitId: Long = 0L): DoctorVisitEntity {
    return DoctorVisitEntity(
        visitId = existingVisitId,
        userId = userId,
        drName = drName,
        specialization = specialization,
        hospitalNameClinic = hospitalNameClinic,
        drEmail = drEmail,
        drPhoneNumber = drPhoneNumber,
        visitDate = visitDate,
        nextVisitDate = nextVisitDate,
        prescriptionUri = prescriptionUri,
        drAddress = drAddress,
        syncId = syncId.ifBlank { UUID.randomUUID().toString() },
        updatedAt = updatedAt,
        isDeleted = isDeleted
    )
}
