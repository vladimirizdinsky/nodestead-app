package io.github.vladimirizdinsky.nodestead.core.session

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json

/** Key of the session in [SecureStorage]. */
internal const val SESSION_KEY = "session"

private val sessionJson = Json { ignoreUnknownKeys = true }

/**
 * Keeps the [Session] in [SecureStorage]. The stored session is loaded when the store is created; a stored value
 * that cannot be decoded is deleted and treated as no session.
 */
class SessionStore(private val storage: SecureStorage) {
    private val _session = MutableStateFlow(load())

    /** The current session, `null` when the app is not set up (or the session was cleared). */
    val session: StateFlow<Session?> = _session.asStateFlow()

    /** Stores [session] and makes it the current one. */
    fun save(session: Session) {
        storage.write(SESSION_KEY, sessionJson.encodeToString(Session.serializer(), session))
        _session.value = session
    }

    /** Deletes the stored session, e.g. on logout or when the server revoked the device token. */
    fun clear() {
        storage.delete(SESSION_KEY)
        _session.value = null
    }

    private fun load(): Session? {
        val stored = storage.read(SESSION_KEY) ?: return null
        return try {
            sessionJson.decodeFromString(Session.serializer(), stored)
        } catch (_: IllegalArgumentException) { // incl. SerializationException
            storage.delete(SESSION_KEY)
            null
        }
    }
}
