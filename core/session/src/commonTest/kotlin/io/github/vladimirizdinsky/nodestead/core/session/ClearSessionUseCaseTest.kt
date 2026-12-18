package io.github.vladimirizdinsky.nodestead.core.session

import kotlin.test.Test
import kotlin.test.assertNull

class ClearSessionUseCaseTest {
    @Test
    fun clearsTheStoredSession() {
        val storage = FakeSecureStorage()
        val store = SessionStore(storage)
        store.save(
            Session(
                serverUrl = "http://server.test",
                token = "secret-token",
                user = SessionUser(id = "u1", name = "Living room tablet", role = "user"),
            ),
        )

        ClearSessionUseCaseImpl(store)()

        assertNull(store.session.value)
        assertNull(storage.value)
    }
}
