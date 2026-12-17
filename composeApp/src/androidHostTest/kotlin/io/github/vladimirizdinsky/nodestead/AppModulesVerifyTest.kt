package io.github.vladimirizdinsky.nodestead

import android.content.Context
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.test.verify.verify
import kotlin.test.Test
import kotlin.time.Duration

/**
 * Static Koin check (JVM only): every definition of [appModules] finds its constructor dependencies. [extraTypes] are
 * constructor parameters that are not Koin definitions (passed directly, created inside the definition or
 * left at their default value).
 */
class AppModulesVerifyTest {
    private val extraTypes = listOf(
        Context::class,
        HttpClientEngine::class,
        HttpClientConfig::class,
        String::class,
        Duration::class,
    )

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun appModulesVerify() {
        val server = ServerConfig(baseUrl = "https://example.com", appVersion = "0.1.0")
        module { includes(appModules(server)) }.verify(extraTypes = extraTypes)
    }
}
