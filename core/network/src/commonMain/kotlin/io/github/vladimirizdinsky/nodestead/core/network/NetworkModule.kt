package io.github.vladimirizdinsky.nodestead.core.network

import io.ktor.client.HttpClient
import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.dsl.onClose

/**
 * Koin module of `core:network`: one shared [HttpClient] (closed when Koin stops) and the [NodesteadApi] using the
 * session's server (or [baseUrl] without a session), sending [appVersion]. Needs `sessionModule` of `core:session`.
 */
fun networkModule(baseUrl: String, appVersion: String): Module = module {
    single { HttpClient() } onClose { it?.close() }
    single { NodesteadApi(get(), get(), baseUrl, appVersion) }
}
