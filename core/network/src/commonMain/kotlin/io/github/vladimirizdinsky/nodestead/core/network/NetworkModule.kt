package io.github.vladimirizdinsky.nodestead.core.network

import io.ktor.client.HttpClient
import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.dsl.onClose

/**
 * Koin module of `core:network`: one shared [HttpClient] (closed when Koin stops) and the [NodesteadApi] of the
 * server at [baseUrl], sending [appVersion]. Authenticated calls use the session of the `SessionStore` (from
 * `sessionModule` of `core:session`).
 */
fun networkModule(baseUrl: String, appVersion: String): Module = module {
    single { HttpClient() } onClose { it?.close() }
    single { NodesteadApi(get(), baseUrl, appVersion, get()) }
}
