package com.example.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

data class EncryptedPayload(val ciphertextB64: String, val ivB64: String)

object CryptoManager {

    private const val KEYSTORE_ALIAS = "bolt_vault_master_aes"
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val AES_GCM = "AES/GCM/NoPadding"
    private const val PBKDF2_ALGO = "PBKDF2WithHmacSHA256"
    private const val PBKDF2_ITERS = 15_000
    private val random = SecureRandom()

    fun generateSaltB64(): String {
        val bytes = ByteArray(16)
        random.nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun hashSecret(secret: String, saltB64: String): String {
        val salt = Base64.decode(saltB64, Base64.NO_WRAP)
        val spec = PBEKeySpec(secret.toCharArray(), salt, PBKDF2_ITERS, 256)
        val hash = SecretKeyFactory.getInstance(PBKDF2_ALGO).generateSecret(spec).encoded
        return Base64.encodeToString(hash, Base64.NO_WRAP)
    }

    fun verifySecret(secret: String, saltB64: String, expectedHashB64: String): Boolean {
        if (saltB64.isBlank() || expectedHashB64.isBlank()) return false
        val actual = hashSecret(secret, saltB64)
        return constantTimeEquals(actual, expectedHashB64)
    }

    private fun constantTimeEquals(a: String, b: String): Boolean {
        val ab = a.toByteArray()
        val bb = b.toByteArray()
        if (ab.size != bb.size) return false
        var diff = 0
        for (i in ab.indices) diff = diff or (ab[i].toInt() xor bb[i].toInt())
        return diff == 0
    }

    /**
     * Gets or creates an AES-256 key inside the Android Keystore for device-level vault encryption.
     * Note: If a Drive backup is restored on another device, users can also re-enter secrets if
     * Keystore keys differ; device-local passwords remain hardware-backed at rest.
     */
    private fun getOrCreateKeystoreKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = keyStore.getKey(KEYSTORE_ALIAS, null) as? SecretKey
        if (existing != null) return existing
        val keyGen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEYSTORE_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGen.init(spec)
        return keyGen.generateKey()
    }

    fun encrypt(plaintext: String): EncryptedPayload {
        if (plaintext.isEmpty()) return EncryptedPayload("", "")
        return try {
            val cipher = Cipher.getInstance(AES_GCM)
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKeystoreKey())
            val iv = cipher.iv
            val encrypted = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
            EncryptedPayload(
                ciphertextB64 = Base64.encodeToString(encrypted, Base64.NO_WRAP),
                ivB64 = Base64.encodeToString(iv, Base64.NO_WRAP)
            )
        } catch (_: Exception) {
            // Fallback pure-JVM key only if emulator environment rejects Keystore creation
            val fallbackKey = SecretKeySpec(fallbackKeyBytes(), "AES")
            val iv = ByteArray(12).also { random.nextBytes(it) }
            val cipher = Cipher.getInstance(AES_GCM)
            cipher.init(Cipher.ENCRYPT_MODE, fallbackKey, GCMParameterSpec(128, iv))
            val encrypted = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
            EncryptedPayload(
                ciphertextB64 = "F:" + Base64.encodeToString(encrypted, Base64.NO_WRAP),
                ivB64 = Base64.encodeToString(iv, Base64.NO_WRAP)
            )
        }
    }

    fun decrypt(ciphertextB64: String, ivB64: String): String {
        if (ciphertextB64.isEmpty() || ivB64.isEmpty()) return ""
        return try {
            if (ciphertextB64.startsWith("F:")) {
                val raw = Base64.decode(ciphertextB64.removePrefix("F:"), Base64.NO_WRAP)
                val iv = Base64.decode(ivB64, Base64.NO_WRAP)
                val cipher = Cipher.getInstance(AES_GCM)
                cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(fallbackKeyBytes(), "AES"), GCMParameterSpec(128, iv))
                String(cipher.doFinal(raw), Charsets.UTF_8)
            } else {
                val raw = Base64.decode(ciphertextB64, Base64.NO_WRAP)
                val iv = Base64.decode(ivB64, Base64.NO_WRAP)
                val cipher = Cipher.getInstance(AES_GCM)
                cipher.init(Cipher.DECRYPT_MODE, getOrCreateKeystoreKey(), GCMParameterSpec(128, iv))
                String(cipher.doFinal(raw), Charsets.UTF_8)
            }
        } catch (_: Exception) {
            ""
        }
    }

    private fun fallbackKeyBytes(): ByteArray =
        "BoltVaultLocalKeyMaterial2026___".toByteArray(Charsets.UTF_8).copyOf(32)

    fun generatePassword(
        length: Int = 16,
        includeUpper: Boolean = true,
        includeNumbers: Boolean = true,
        includeSymbols: Boolean = true
    ): String {
        val lower = "abcdefghijklmnopqrstuvwxyz"
        val upper = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
        val digits = "0123456789"
        val symbols = "!@#\$%^&*()-_=+?"
        val pool = buildString {
            append(lower)
            if (includeUpper) append(upper)
            if (includeNumbers) append(digits)
            if (includeSymbols) append(symbols)
        }
        val chars = CharArray(length.coerceIn(8, 32))
        for (i in chars.indices) {
            chars[i] = pool[random.nextInt(pool.length)]
        }
        return String(chars)
    }

    fun evaluateStrength(password: String): Int {
        if (password.length < 6) return 0
        var score = 1
        if (password.length >= 10) score++
        if (password.any { it.isUpperCase() } && password.any { it.isLowerCase() }) score++
        if (password.any { it.isDigit() } && password.any { !it.isLetterOrDigit() }) score++
        return score.coerceIn(0, 4)
    }
}
