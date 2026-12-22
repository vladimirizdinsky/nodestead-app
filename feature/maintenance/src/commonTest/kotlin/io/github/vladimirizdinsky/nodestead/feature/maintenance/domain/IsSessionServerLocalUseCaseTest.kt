package io.github.vladimirizdinsky.nodestead.feature.maintenance.domain

import io.github.vladimirizdinsky.nodestead.core.session.ObserveSessionUseCase
import io.github.vladimirizdinsky.nodestead.core.session.Session
import io.github.vladimirizdinsky.nodestead.core.session.SessionUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class IsSessionServerLocalUseCaseTest {
    private val sessions = MutableStateFlow<Session?>(null)
    private val isSessionServerLocal = IsSessionServerLocalUseCaseImpl(ObserveSessionUseCase { sessions })

    private fun session(serverUrl: String) =
        Session(serverUrl, "device-token", SessionUser("u1", "Kitchen tablet", "user"))

    @Test
    fun localServerIsLocal() {
        sessions.value = session("http://192.168.1.20:8080")

        assertTrue(isSessionServerLocal())
    }

    @Test
    fun publicServerIsNotLocal() {
        sessions.value = session("https://home.example.org")

        assertFalse(isSessionServerLocal())
    }

    @Test
    fun noSessionIsNotLocal() {
        assertFalse(isSessionServerLocal())
    }

    @Test
    fun followsTheCurrentSession() {
        sessions.value = session("https://home.example.org")
        assertFalse(isSessionServerLocal())

        sessions.value = session("http://nodestead.local")
        assertTrue(isSessionServerLocal())
    }
}
