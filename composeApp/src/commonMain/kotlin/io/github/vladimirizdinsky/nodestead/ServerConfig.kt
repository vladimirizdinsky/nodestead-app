package io.github.vladimirizdinsky.nodestead

/**
 * Server the app talks to. The base URL is always injected by the entry point; nothing below `App()` reads it from
 * anywhere else. Later it comes from the invitation link; until then debug builds use [developmentServerConfig].
 */
data class ServerConfig(val baseUrl: String, val appVersion: String)

/** Fixed development server URL of the platform (debug builds only). */
internal expect val DEVELOPMENT_SERVER_URL: String

/** Debug-only server configuration pointing at a server running on the development machine. */
fun developmentServerConfig(appVersion: String): ServerConfig = ServerConfig(DEVELOPMENT_SERVER_URL, appVersion)
