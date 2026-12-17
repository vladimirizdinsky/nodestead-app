package io.github.vladimirizdinsky.nodestead

import android.app.Application
import org.koin.android.ext.koin.androidContext

/** Starts Koin once per process, so objects survive configuration changes of [MainActivity]. */
class NodesteadApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin(BuildConfig.VERSION_NAME) { androidContext(this@NodesteadApplication) }
    }
}
