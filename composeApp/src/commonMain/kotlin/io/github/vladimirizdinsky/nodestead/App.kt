package io.github.vladimirizdinsky.nodestead

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import io.github.vladimirizdinsky.nodestead.core.network.NodesteadApi
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.ServerStatusApi
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.ServerStatusController
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.isDown
import io.github.vladimirizdinsky.nodestead.feature.maintenance.ui.MaintenanceScreen
import io.github.vladimirizdinsky.nodestead.ui.theme.NodesteadTheme
import io.ktor.client.HttpClient

/**
 * Root of the app. With a [server] the app checks its status on start and resume and shows the maintenance screen
 * while it is in maintenance or unavailable; without one (no server address yet) only the content is shown.
 */
@Composable
@Preview
fun App(server: ServerConfig? = null) {
    NodesteadTheme {
        Scaffold { innerPadding ->
            val modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
            if (server == null) {
                Content(modifier)
            } else {
                ServerAwareContent(server, modifier)
            }
        }
    }
}

@Composable
private fun ServerAwareContent(server: ServerConfig, modifier: Modifier) {
    val scope = rememberCoroutineScope()
    val httpClient = remember(server) { HttpClient() }
    DisposableEffect(httpClient) {
        onDispose { httpClient.close() }
    }
    val controller = remember(server, httpClient) {
        val api = NodesteadApi(httpClient, server.baseUrl, server.appVersion)
        ServerStatusController(ServerStatusApi { api.getStatus() }, scope)
    }
    // ON_RESUME is also delivered right after start, so this covers both app start and resume
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { controller.check() }

    val state by controller.state.collectAsState()
    if (state.isDown) {
        MaintenanceScreen(state, modifier)
    } else {
        Content(modifier)
    }
}

@Composable
private fun Content(modifier: Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(
            text = "Nodestead",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}
