package io.github.vladimirizdinsky.nodestead.core.session

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ObserveSessionUseCaseTest {
    private val session = Session(
        serverUrl = "http://server.test",
        token = "secret-token",
        user = SessionUser(id = "u1", name = "Living room tablet", role = "user"),
    )

    @Test
    fun withoutSessionGivesNull() {
        val observeSession = ObserveSessionUseCaseImpl(SessionStore(FakeSecureStorage()))

        assertNull(observeSession().value)
    }

    @Test
    fun followsSaveAndClearOfTheStore() {
        val store = SessionStore(FakeSecureStorage())
        val sessions = ObserveSessionUseCaseImpl(store)()

        store.save(session)
        assertEquals(session, sessions.value)

        store.clear()
        assertNull(sessions.value)
    }
}
