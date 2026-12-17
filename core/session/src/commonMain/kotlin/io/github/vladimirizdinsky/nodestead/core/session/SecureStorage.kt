package io.github.vladimirizdinsky.nodestead.core.session

/**
 * Encrypted key-value storage of the platform: Android Keystore ([secureStorageModule] on Android),
 * iOS Keychain (on iOS). Fakes replace it in tests.
 */
interface SecureStorage {
    /** The value stored under [key], `null` when there is none or it cannot be read. */
    fun read(key: String): String?

    /** Stores [value] under [key], replacing a previous value; throws when the platform storage fails. */
    fun write(key: String, value: String)

    /** Removes the value stored under [key]; does nothing when there is none. */
    fun delete(key: String)
}
