package io.github.vladimirizdinsky.nodestead.core.session

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private const val ANDROID_KEYSTORE = "AndroidKeyStore"
private const val KEY_ALIAS = "nodestead_session"

// excluded from backups and device transfer by androidApp/src/main/res/xml/{backup_rules,data_extraction_rules}.xml
private const val PREFERENCES_NAME = "nodestead_session"
private const val PREFERENCE_KEY = "session"
private const val TRANSFORMATION = "AES/GCM/NoPadding"
private const val KEY_SIZE_BITS = 256
private const val GCM_IV_SIZE_BYTES = 12
private const val GCM_TAG_SIZE_BITS = 128

/**
 * [SecureStorage] that encrypts the value with AES-GCM using a key kept in the Android Keystore (the key never
 * leaves it) and stores `IV + ciphertext` as Base64 in private shared preferences.
 */
internal class KeystoreSecureStorage(context: Context) : SecureStorage {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    override fun read(): String? {
        val stored = preferences.getString(PREFERENCE_KEY, null) ?: return null
        val bytes = Base64.decode(stored, Base64.NO_WRAP)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(
            Cipher.DECRYPT_MODE,
            key(),
            GCMParameterSpec(GCM_TAG_SIZE_BITS, bytes, 0, GCM_IV_SIZE_BYTES),
        )
        val plain = cipher.doFinal(bytes, GCM_IV_SIZE_BYTES, bytes.size - GCM_IV_SIZE_BYTES)
        return plain.decodeToString()
    }

    override fun write(value: String) {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val encrypted = cipher.iv + cipher.doFinal(value.encodeToByteArray())
        preferences.edit().putString(PREFERENCE_KEY, Base64.encodeToString(encrypted, Base64.NO_WRAP)).commit()
    }

    override fun delete() {
        preferences.edit().remove(PREFERENCE_KEY).commit()
    }

    private fun key(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val purposes = KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        val spec = KeyGenParameterSpec.Builder(KEY_ALIAS, purposes)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(KEY_SIZE_BITS)
            .build()
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
            .apply { init(spec) }
            .generateKey()
    }
}
