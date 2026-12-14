package io.github.vladimirizdinsky.nodestead

import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.test.verify.verify
import kotlin.test.Test

/**
 * Static Koin check (JVM only): every definition of [appModules] finds its constructor dependencies. [extraTypes] are
 * constructor parameters that are not Koin definitions (passed directly or created inside the definition).
 */
class AppModulesVerifyTest {
    private val extraTypes = listOf(
        HttpClientEngine::class,
        HttpClientConfig::class,
        String::class,
    )

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun appModulesVerify() {
        val server = ServerConfig(baseUrl = "https://example.com", appVersion = "0.1.0")
        module { includes(appModules(server)) }.verify(extraTypes = extraTypes)
    }
}
