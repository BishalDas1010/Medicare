package com.example.madicare.encryption.mapper

import com.example.madicare.DATABASE.medicine_details
import com.example.madicare.encryption.EncryptionManager

fun medicine_details.toEncrypted(
    encryption: EncryptionManager
): medicine_details {
    return copy(
        medicineName = encryption.encrypt(medicineName),
        strength = encryption.encrypt(strength),
        dosageForm = encryption.encrypt(dosageForm) ?: dosageForm,
        quantityUnit = encryption.encrypt(quantityUnit) ?: quantityUnit,
        dosePerTime = encryption.encrypt(dosePerTime) ?: dosePerTime,
        howOften = encryption.encrypt(howOften) ?: howOften,
        selectedDays = encryption.encrypt(selectedDays) ?: selectedDays,
        time = encryption.encrypt(time) ?: time,
        doseTimesJson = encryption.encrypt(doseTimesJson) ?: doseTimesJson,
        startDate = encryption.encrypt(startDate) ?: startDate,
        endDate = encryption.encrypt(endDate) ?: endDate,
        notes = encryption.encrypt(notes) ?: notes,
        historyLogsJson = encryption.encrypt(historyLogsJson) ?: historyLogsJson
    )
}

fun medicine_details.toDecrypted(
    encryption: EncryptionManager
): medicine_details {
    return copy(
        medicineName = encryption.decrypt(medicineName),
        strength = encryption.decrypt(strength),
        dosageForm = encryption.decrypt(dosageForm) ?: "Tablet",
        quantityUnit = encryption.decrypt(quantityUnit) ?: "Tablets",
        dosePerTime = encryption.decrypt(dosePerTime) ?: "1 tablet",
        howOften = encryption.decrypt(howOften) ?: "Every day",
        selectedDays = encryption.decrypt(selectedDays) ?: "",
        time = encryption.decrypt(time) ?: "8:00 AM",
        doseTimesJson = encryption.decrypt(doseTimesJson) ?: "8:00 AM",
        startDate = encryption.decrypt(startDate) ?: "",
        endDate = encryption.decrypt(endDate) ?: "",
        notes = encryption.decrypt(notes) ?: "",
        historyLogsJson = encryption.decrypt(historyLogsJson) ?: ""
    )
}
