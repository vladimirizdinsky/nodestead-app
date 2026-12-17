package io.github.vladimirizdinsky.nodestead.core.network

import io.github.vladimirizdinsky.nodestead.core.session.SecureStorage

/** In-memory [SecureStorage] for tests. */
class InMemorySecureStorage(private var value: String? = null) : SecureStorage {
    override fun read(): String? = value

    override fun write(value: String) {
        this.value = value
    }

    override fun delete() {
        value = null
    }
}
