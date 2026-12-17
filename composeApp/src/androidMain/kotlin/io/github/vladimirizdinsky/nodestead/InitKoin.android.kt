package io.github.vladimirizdinsky.nodestead

import android.content.Context
import org.koin.dsl.module

/** [initKoin] for Android: provides the application [context], needed by the Keystore storage of `core:session`. */
fun initKoin(server: ServerConfig?, context: Context) {
    val applicationContext = context.applicationContext
    initKoin(server, module { single<Context> { applicationContext } })
}
