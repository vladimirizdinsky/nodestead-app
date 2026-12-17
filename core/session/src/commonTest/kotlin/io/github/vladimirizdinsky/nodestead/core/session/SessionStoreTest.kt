package io.github.vladimirizdinsky.nodestead.core.session

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** In-memory [SecureStorage] standing in for the Keystore / Keychain. */
private class FakeSecureStorage : SecureStorage {
    val values = mutableMapOf<String, String>()

    override fun read(key: String): String? = values[key]

    override fun write(key: String, value: String) {
        values[key] = value
    }

    override fun delete(key: String) {
        values.remove(key)
    }
}

class SessionStoreTest {
    private val storage = FakeSecureStorage()
    private val session = Session(
        serverUrl = "http://server.test:8080",
        token = "secret-token",
        user = User(id = "u1", name = "Alex", role = Role.ADMIN),
    )

    @Test
    fun emptyStorageGivesNoSession() {
        assertNull(SessionStore(storage).session.value)
    }

    @Test
    fun saveUpdatesSessionAndStoresIt() {
        val store = SessionStore(storage)

        store.save(session)

        assertEquals(session, store.session.value)
        assertTrue(storage.values.containsKey(SESSION_KEY))
    }

    @Test
    fun savedSessionIsLoadedByNewStore() {
        SessionStore(storage).save(session)

        assertEquals(session, SessionStore(storage).session.value)
    }

    @Test
    fun allRolesSurviveStorage() {
        Role.entries.forEach { role ->
            val withRole = session.copy(user = session.user.copy(role = role))
            SessionStore(storage).save(withRole)

            assertEquals(withRole, SessionStore(storage).session.value)
        }
    }

    @Test
    fun clearRemovesSessionFromStateAndStorage() {
        val store = SessionStore(storage)
        store.save(session)

        store.clear()

        assertNull(store.session.value)
        assertFalse(storage.values.containsKey(SESSION_KEY))
        assertNull(SessionStore(storage).session.value)
    }

    @Test
    fun corruptStoredValueGivesNoSessionAndIsDeleted() {
        storage.values[SESSION_KEY] = """{"serverUrl":"http://server.test"}"""

        assertNull(SessionStore(storage).session.value)
        assertFalse(storage.values.containsKey(SESSION_KEY))
    }

    @Test
    fun toStringHidesToken() {
        assertFalse(session.toString().contains(session.token))
    }
}
