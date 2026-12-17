package io.github.vladimirizdinsky.nodestead.core.session

/**
 * Platform storage for one secret value: encrypted with an Android Keystore key on Android, the Keychain on iOS.
 * Implementations may throw when the value cannot be read (e.g. the key is gone after a backup restore).
 */
interface SecureStorage {
    /** The stored value, or `null` when nothing is stored. */
    fun read(): String?

    /** Stores [value], replacing the previous one. */
    fun write(value: String)

    /** Removes the stored value; does nothing when nothing is stored. */
    fun delete()
}
