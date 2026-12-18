package io.github.vladimirizdinsky.nodestead

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

/**
 * Shows [App]. Deep links (`nodestead://invite?link=…`, see `AndroidManifest.xml`) are passed on as [deepLinks]:
 * the launch intent only on a fresh start (not again after a configuration change), later ones from [onNewIntent].
 */
class MainActivity : ComponentActivity() {
    private val _deepLinks = Channel<String>(Channel.BUFFERED)
    private val deepLinks: Flow<String> = _deepLinks.receiveAsFlow()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) offerDeepLink(intent)
        setContent { App(deepLinks) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        offerDeepLink(intent)
    }

    private fun offerDeepLink(intent: Intent?) {
        intent
            ?.takeIf { it.action == Intent.ACTION_VIEW }
            // reopened from recents: the deep link was already handled
            ?.takeIf { it.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY == 0 }
            ?.dataString
            ?.let { _deepLinks.trySend(it) }
    }
}
