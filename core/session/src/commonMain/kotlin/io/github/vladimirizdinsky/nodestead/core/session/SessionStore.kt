package io.github.vladimirizdinsky.nodestead.core.session

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json

private val sessionJson = Json { ignoreUnknownKeys = true }

/**
 * Keeps the current [Session] in [storage]. The stored session is loaded once on creation; a stored value that
 * cannot be read or decoded is removed, so the app starts without a session instead of failing.
 */
class SessionStore(private val storage: SecureStorage) {
    private val _session = MutableStateFlow(load())

    /** The current session, `null` when the app is not set up (or the session was cleared). */
    val session: StateFlow<Session?> = _session.asStateFlow()

    /** Stores [session] and makes it the current one. */
    fun save(session: Session) {
        storage.write(sessionJson.encodeToString(Session.serializer(), session))
        _session.value = session
    }

    /**
     * Removes the stored session (logout or a revoked device token). The current session is `null` afterwards even
     * when the platform storage fails (the failure is rethrown).
     */
    fun clear() {
        _session.value = null
        storage.delete()
    }

    @Suppress("TooGenericExceptionCaught") // any unreadable value means "no session"
    private fun load(): Session? = try {
        storage.read()?.let { sessionJson.decodeFromString(Session.serializer(), it) }
    } catch (_: Exception) {
        storage.delete()
        null
    }
}
