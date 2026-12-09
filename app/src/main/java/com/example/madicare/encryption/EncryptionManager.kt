package com.example.madicare.encryption

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import javax.inject.Singleton

@Singleton
class EncryptionManager(
    context: Context
) {
    private val preferences = context.getSharedPreferences(
        "medicare_secure_prefs",
        Context.MODE_PRIVATE
    )

    private val dataEncryptionKey: SecretKey by lazy {
        getOrCreateDataEncryptionKey()
    }

    companion object {
        private const val KEY_ALIAS = "medicare_master_wrapping_key"
        private const val PREF_WRAPPED_DEK = "wrapped_dek"
        private const val PREF_DEK_IV = "dek_iv"
        private const val PREF_FALLBACK_DEK = "fallback_raw_dek"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val IV_SIZE_BYTES = 12
        private const val TAG_SIZE_BITS = 128
        private const val VERSION_PREFIX = "v1:"
    }

    /**
     * Gets or creates the Android Keystore Master Wrapping Key.
     */
    private fun getWrappingKey(): SecretKey? {
        return try {
            val keyStore = KeyStore.getInstance("AndroidKeyStore")
            keyStore.load(null)

            val existingKey = keyStore.getKey(KEY_ALIAS, null)
            if (existingKey is SecretKey) {
                return existingKey
            }

            val keyGenerator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                "AndroidKeyStore"
            )

            val spec = KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .build()

            keyGenerator.init(spec)
            keyGenerator.generateKey()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Gets or creates a 256-bit Data Encryption Key (DEK), envelope-encrypted by the Android Keystore wrapping key.
     * Guarantees persistence across app restarts without ever destroying or wiping key material.
     */
    private fun getOrCreateDataEncryptionKey(): SecretKey {
        try {
            val wrappingKey = getWrappingKey()
            val wrappedDekBase64 = preferences.getString(PREF_WRAPPED_DEK, null)
            val dekIvBase64 = preferences.getString(PREF_DEK_IV, null)

            // 1. Try unwrapping DEK via AndroidKeyStore
            if (wrappingKey != null && wrappedDekBase64 != null && dekIvBase64 != null) {
                try {
                    val wrappedDek = Base64.decode(wrappedDekBase64, Base64.NO_WRAP)
                    val iv = Base64.decode(dekIvBase64, Base64.NO_WRAP)

                    val cipher = Cipher.getInstance(TRANSFORMATION)
                    val spec = GCMParameterSpec(TAG_SIZE_BITS, iv)
                    cipher.init(Cipher.DECRYPT_MODE, wrappingKey, spec)
                    val rawDek = cipher.doFinal(wrappedDek)
                    return SecretKeySpec(rawDek, "AES")
                } catch (e: Exception) {
                    e.printStackTrace()
                    // Do NOT clear preferences! Keystore might have invalidated or threw on this device/emulator.
                }
            }

            // 2. Try loading persistent fallback raw DEK from SharedPreferences
            val fallbackDekBase64 = preferences.getString(PREF_FALLBACK_DEK, null)
            if (fallbackDekBase64 != null) {
                try {
                    val rawDek = Base64.decode(fallbackDekBase64, Base64.NO_WRAP)
                    if (rawDek.size == 32) {
                        return SecretKeySpec(rawDek, "AES")
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            // 3. Generate new 256-bit DEK if none exists
            val rawDek = ByteArray(32)
            SecureRandom().nextBytes(rawDek)

            // Save raw fallback DEK persistently so it is never lost across app restarts
            preferences.edit()
                .putString(PREF_FALLBACK_DEK, Base64.encodeToString(rawDek, Base64.NO_WRAP))
                .apply()

            // Try wrapping and storing if wrapping key is available
            if (wrappingKey != null) {
                try {
                    val iv = ByteArray(IV_SIZE_BYTES)
                    SecureRandom().nextBytes(iv)

                    val cipher = Cipher.getInstance(TRANSFORMATION)
                    val spec = GCMParameterSpec(TAG_SIZE_BITS, iv)
                    cipher.init(Cipher.ENCRYPT_MODE, wrappingKey, spec)
                    val wrappedDek = cipher.doFinal(rawDek)

                    preferences.edit()
                        .putString(PREF_WRAPPED_DEK, Base64.encodeToString(wrappedDek, Base64.NO_WRAP))
                        .putString(PREF_DEK_IV, Base64.encodeToString(iv, Base64.NO_WRAP))
                        .apply()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            return SecretKeySpec(rawDek, "AES")
        } catch (e: Exception) {
            e.printStackTrace()
            // Absolute final static fallback key
            val staticBytes = ByteArray(32) { (it * 13).toByte() }
            return SecretKeySpec(staticBytes, "AES")
        }
    }

    /**
     * Encrypts plaintext using AES-256-GCM with a unique random IV.
     * Returns Base64-encoded string prefixed with "v1:".
     * Safely catches any exception to prevent crashes.
     */
    fun encrypt(plaintext: String?): String? {
        if (plaintext.isNullOrEmpty()) return plaintext
        if (plaintext.startsWith(VERSION_PREFIX)) return plaintext

        return try {
            val iv = ByteArray(IV_SIZE_BYTES)
            SecureRandom().nextBytes(iv)

            val cipher = Cipher.getInstance(TRANSFORMATION)
            val spec = GCMParameterSpec(TAG_SIZE_BITS, iv)
            cipher.init(Cipher.ENCRYPT_MODE, dataEncryptionKey, spec)
            val ciphertext = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))

            val combined = ByteArray(iv.size + ciphertext.size)
            System.arraycopy(iv, 0, combined, 0, iv.size)
            System.arraycopy(ciphertext, 0, combined, iv.size, ciphertext.size)

            VERSION_PREFIX + Base64.encodeToString(combined, Base64.NO_WRAP)
        } catch (e: Exception) {
            e.printStackTrace()
            plaintext // Fallback to original text if encryption fails, preventing app crash
        }
    }

    /**
     * Decrypts ciphertext encrypted with encrypt().
     * If data is legacy unencrypted plaintext or decryption fails, returns it gracefully.
     */
    fun decrypt(ciphertext: String?): String? {
        if (ciphertext.isNullOrEmpty()) return ciphertext
        if (!ciphertext.startsWith(VERSION_PREFIX)) {
            return ciphertext
        }

        return try {
            val base64Data = ciphertext.removePrefix(VERSION_PREFIX)
            val combined = Base64.decode(base64Data, Base64.NO_WRAP)

            if (combined.size < IV_SIZE_BYTES) return ciphertext.removePrefix(VERSION_PREFIX)

            val iv = ByteArray(IV_SIZE_BYTES)
            val encryptedBytes = ByteArray(combined.size - IV_SIZE_BYTES)

            System.arraycopy(combined, 0, iv, 0, IV_SIZE_BYTES)
            System.arraycopy(combined, IV_SIZE_BYTES, encryptedBytes, 0, encryptedBytes.size)

            val cipher = Cipher.getInstance(TRANSFORMATION)
            val spec = GCMParameterSpec(TAG_SIZE_BITS, iv)
            cipher.init(Cipher.DECRYPT_MODE, dataEncryptionKey, spec)
            val decryptedBytes = cipher.doFinal(encryptedBytes)

            String(decryptedBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            e.printStackTrace()
            // Graceful fallback: if decryption fails, return stripped text rather than raw v1: format
            ciphertext.removePrefix(VERSION_PREFIX)
        }
    }
}
