package io.github.vladimirizdinsky.nodestead

import android.app.Application
import org.koin.android.ext.koin.androidContext

/** Starts Koin once per process, so objects survive configuration changes of [MainActivity]. */
class NodesteadApplication : Application() {
    /** Debug builds talk to the development server; release builds have no server address until onboarding exists. */
    val server: ServerConfig? by lazy {
        if (BuildConfig.DEBUG) developmentServerConfig(BuildConfig.VERSION_NAME) else null
    }

    override fun onCreate() {
        super.onCreate()
        initKoin(server) { androidContext(this@NodesteadApplication) }
    }
}
