package io.github.vladimirizdinsky.nodestead

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // Debug builds talk to the development server; release builds have no server address until onboarding exists
        val server = if (BuildConfig.DEBUG) developmentServerConfig(BuildConfig.VERSION_NAME) else null
        setContent { App(server) }
    }
}
