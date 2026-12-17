package io.github.vladimirizdinsky.nodestead.core.session

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.koin.core.module.Module
import org.koin.dsl.module
import java.security.GeneralSecurityException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private const val ANDROID_KEYSTORE = "AndroidKeyStore"
private const val KEY_ALIAS = "nodestead_secure_storage"
private const val PREFERENCES_NAME = "nodestead_secure_storage"
private const val TRANSFORMATION = "AES/GCM/NoPadding"
private const val KEY_SIZE_BITS = 256
private const val TAG_LENGTH_BITS = 128
private const val IV_LENGTH_BYTES = 12

/** Needs an Android `Context` in Koin (provided by the app's entry point). */
internal actual val secureStorageModule: Module = module {
    single<SecureStorage> { KeystoreSecureStorage(get()) }
}

/**
 * [SecureStorage] encrypting each value with an AES-GCM key that never leaves the Android Keystore. The encrypted
 * values (IV + ciphertext, Base64) live in private shared preferences. A value that cannot be decrypted (e.g. the
 * key was lost) reads as `null`.
 */
internal class KeystoreSecureStorage(context: Context) : SecureStorage {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    @Suppress("TooGenericExceptionCaught") // see the RuntimeException catch below
    override fun read(key: String): String? {
        val stored = preferences.getString(key, null) ?: return null
        return try {
            val bytes = Base64.decode(stored, Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(
                Cipher.DECRYPT_MODE,
                secretKey(),
                GCMParameterSpec(TAG_LENGTH_BITS, bytes, 0, IV_LENGTH_BYTES),
            )
            cipher.doFinal(bytes, IV_LENGTH_BYTES, bytes.size - IV_LENGTH_BYTES).decodeToString()
        } catch (_: GeneralSecurityException) {
            null
        } catch (_: RuntimeException) {
            null // invalid Base64 or a broken Keystore (e.g. ProviderException) – never crash at startup
        }
    }

    override fun write(key: String, value: String) {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey())
        val encrypted = cipher.iv + cipher.doFinal(value.encodeToByteArray())
        preferences.edit().putString(key, Base64.encodeToString(encrypted, Base64.NO_WRAP)).commit()
    }

    override fun delete(key: String) {
        preferences.edit().remove(key).commit()
    }

    @Synchronized // a first read and write must not both generate a key
    private fun secretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(KEY_SIZE_BITS)
                .build(),
        )
        return generator.generateKey()
    }
}
