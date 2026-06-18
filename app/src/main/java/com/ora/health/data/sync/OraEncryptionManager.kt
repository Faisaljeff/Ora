package com.ora.health.data.sync

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Client-side AES-256-GCM encryption using the Android Keystore.
 *
 * Privacy guarantee:
 *   • The encryption key is generated once on-device and stored in the
 *     hardware-backed Android Keystore — it NEVER leaves the device.
 *   • Health data is encrypted HERE, before any network call.
 *   • Supabase receives ciphertext only. Even if their database is breached
 *     or subpoenaed, no health data is readable.
 *
 * This is what makes Ora structurally more private than Clue or Flo —
 * it's an architectural guarantee, not a policy promise.
 */
@Singleton
class OraEncryptionManager @Inject constructor() {

    companion object {
        private const val KEY_ALIAS        = "ora_sync_key_v1"
        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val TRANSFORMATION   = "AES/GCM/NoPadding"
        private const val GCM_TAG_BITS     = 128
    }

    private val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).also { it.load(null) }

    private fun getOrCreateKey(): SecretKey {
        if (!keyStore.containsAlias(KEY_ALIAS)) {
            KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER).apply {
                init(
                    KeyGenParameterSpec.Builder(
                        KEY_ALIAS,
                        KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                    )
                        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                        .setKeySize(256)
                        .setUserAuthenticationRequired(false) // lock handled separately by biometric
                        .build()
                )
                generateKey()
            }
        }
        return (keyStore.getEntry(KEY_ALIAS, null) as KeyStore.SecretKeyEntry).secretKey
    }

    data class EncryptedPayload(
        val ciphertext: String,   // base64-encoded
        val iv: String            // base64-encoded 12-byte GCM IV
    )

    /** Encrypt a plaintext string → (ciphertext, iv) pair, both base64-encoded. */
    fun encrypt(plaintext: String): EncryptedPayload {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val cipherBytes = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
        return EncryptedPayload(
            ciphertext = Base64.encodeToString(cipherBytes, Base64.NO_WRAP),
            iv = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
        )
    }

    /** Decrypt a (ciphertext, iv) pair back to the original plaintext string. */
    fun decrypt(ciphertext: String, iv: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        val gcmSpec = GCMParameterSpec(
            GCM_TAG_BITS,
            Base64.decode(iv, Base64.NO_WRAP)
        )
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), gcmSpec)
        val plainBytes = cipher.doFinal(Base64.decode(ciphertext, Base64.NO_WRAP))
        return String(plainBytes, Charsets.UTF_8)
    }

    /** True if the key exists in the Keystore (i.e. user has set up sync before). */
    fun hasKey(): Boolean = keyStore.containsAlias(KEY_ALIAS)
}
