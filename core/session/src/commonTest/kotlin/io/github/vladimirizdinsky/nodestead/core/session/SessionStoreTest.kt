package io.github.vladimirizdinsky.nodestead.core.session

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class SessionStoreTest {
    private val session = Session(
        serverUrl = "http://server.test",
        token = "secret-token",
        user = SessionUser(id = "u1", name = "Living room tablet", role = "user"),
    )

    @Test
    fun emptyStorageHasNoSession() {
        assertNull(SessionStore(FakeSecureStorage()).session.value)
    }

    @Test
    fun saveUpdatesSessionAndStorage() {
        val storage = FakeSecureStorage()
        val store = SessionStore(storage)

        store.save(session)

        assertEquals(session, store.session.value)
        assertNotNull(storage.value)
    }

    @Test
    fun savedSessionIsLoadedByNewStore() {
        val storage = FakeSecureStorage()
        SessionStore(storage).save(session)

        assertEquals(session, SessionStore(storage).session.value)
    }

    @Test
    fun clearRemovesSessionAndStoredValue() {
        val storage = FakeSecureStorage()
        val store = SessionStore(storage)
        store.save(session)

        store.clear()

        assertNull(store.session.value)
        assertNull(storage.value)
        assertNull(SessionStore(storage).session.value)
    }

    @Test
    fun corruptStoredValueIsRemoved() {
        val storage = FakeSecureStorage(value = "not json")

        val store = SessionStore(storage)

        assertNull(store.session.value)
        assertNull(storage.value)
    }

    @Test
    fun unreadableStoredValueGivesNoSession() {
        assertNull(SessionStore(FakeSecureStorage(value = "x", failOnRead = true)).session.value)
    }

    @Test
    fun toStringHidesToken() {
        assertFalse(session.toString().contains(session.token))
    }
}
