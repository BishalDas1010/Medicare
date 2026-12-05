package com.example.madicare.encryption.mapper

import com.example.madicare.DATABASE.ProfileEntity
import com.example.madicare.encryption.EncryptionManager

fun ProfileEntity.toEncrypted(encryption: EncryptionManager): ProfileEntity {
    return copy(
        person_Frist_nameval = encryption.encrypt(person_Frist_nameval) ?: person_Frist_nameval,
        person_Last_name = encryption.encrypt(person_Last_name) ?: person_Last_name,
        gender = encryption.encrypt(gender),
        phoneNumber = encryption.encrypt(phoneNumber) ?: phoneNumber,
        emailaddress = encryption.encrypt(emailaddress) ?: emailaddress
    )
}

fun ProfileEntity.toDecrypted(encryption: EncryptionManager): ProfileEntity {
    return copy(
        person_Frist_nameval = encryption.decrypt(person_Frist_nameval) ?: person_Frist_nameval,
        person_Last_name = encryption.decrypt(person_Last_name) ?: person_Last_name,
        gender = encryption.decrypt(gender),
        phoneNumber = encryption.decrypt(phoneNumber) ?: phoneNumber,
        emailaddress = encryption.decrypt(emailaddress) ?: emailaddress
    )
}
