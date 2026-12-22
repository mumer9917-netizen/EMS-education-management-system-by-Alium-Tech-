package com.example.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object KeystoreCryptoManager {
  private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
  private const val KEY_ALIAS = "ems_local_aes_key_v1"
  private const val AES_GCM_MODE = "AES/GCM/NoPadding"
  private const val GCM_TAG_BITS = 128

  fun hashSecret(secret: String): String {
    val bytes =
      MessageDigest.getInstance("SHA-256")
        .digest(("EMS_SALT_V1:$secret").toByteArray(StandardCharsets.UTF_8))
    return bytes.joinToString("") { "%02x".format(it) }
  }

  fun computeChecksum(payload: String): String {
    val bytes =
      MessageDigest.getInstance("SHA-256")
        .digest(payload.toByteArray(StandardCharsets.UTF_8))
    return bytes.joinToString("") { "%02x".format(it) }
  }

  fun encryptText(plainText: String): String {
    if (plainText.isBlank()) return ""
    return runCatching {
      val cipher = Cipher.getInstance(AES_GCM_MODE)
      cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
      val iv = cipher.iv
      val cipherBytes = cipher.doFinal(plainText.toByteArray(StandardCharsets.UTF_8))
      val ivB64 = Base64.encodeToString(iv, Base64.NO_WRAP)
      val dataB64 = Base64.encodeToString(cipherBytes, Base64.NO_WRAP)
      "KS:$ivB64:$dataB64"
    }.getOrElse {
      "HASH:${hashSecret(plainText)}"
    }
  }

  fun verifyEncryptedSecret(candidate: String, stored: String): Boolean {
    if (stored.isBlank() || candidate.isBlank()) return false
    if (stored.startsWith("HASH:")) {
      return stored == "HASH:${hashSecret(candidate)}"
    }
    val decrypted = decryptText(stored)
    return decrypted != null && decrypted == candidate
  }

  fun decryptText(encoded: String): String? {
    if (!encoded.startsWith("KS:")) return null
    val parts = encoded.split(":")
    if (parts.size != 3) return null
    return runCatching {
      val iv = Base64.decode(parts[1], Base64.NO_WRAP)
      val data = Base64.decode(parts[2], Base64.NO_WRAP)
      val cipher = Cipher.getInstance(AES_GCM_MODE)
      cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), GCMParameterSpec(GCM_TAG_BITS, iv))
      String(cipher.doFinal(data), StandardCharsets.UTF_8)
    }.getOrNull()
  }

  private fun getOrCreateSecretKey(): SecretKey {
    val ks = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
    val existing = ks.getKey(KEY_ALIAS, null) as? SecretKey
    if (existing != null) return existing
    val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
    val spec =
      KeyGenParameterSpec.Builder(
        KEY_ALIAS,
        KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
      )
        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
        .setKeySize(256)
        .build()
    keyGenerator.init(spec)
    return keyGenerator.generateKey()
  }
}
