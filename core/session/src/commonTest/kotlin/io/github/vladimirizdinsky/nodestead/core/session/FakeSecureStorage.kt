package io.github.vladimirizdinsky.nodestead.core.session

/** In-memory [SecureStorage]; [failOnRead] simulates a value that can no longer be decrypted. */
class FakeSecureStorage(var value: String? = null, private val failOnRead: Boolean = false) : SecureStorage {
    override fun read(): String? {
        check(!failOnRead) { "cannot decrypt" }
        return value
    }

    override fun write(value: String) {
        this.value = value
    }

    override fun delete() {
        value = null
    }
}
