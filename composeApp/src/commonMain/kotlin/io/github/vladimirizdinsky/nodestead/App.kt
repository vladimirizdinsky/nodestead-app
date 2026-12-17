package io.github.vladimirizdinsky.nodestead

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import io.github.vladimirizdinsky.nodestead.feature.maintenance.ui.MaintenanceIntent
import io.github.vladimirizdinsky.nodestead.feature.maintenance.ui.MaintenanceScreen
import io.github.vladimirizdinsky.nodestead.feature.maintenance.ui.MaintenanceViewModel
import io.github.vladimirizdinsky.nodestead.feature.onboarding.ui.OnboardingScreen
import io.github.vladimirizdinsky.nodestead.feature.onboarding.ui.OnboardingViewModel
import io.github.vladimirizdinsky.nodestead.core.session.SessionStore
import io.github.vladimirizdinsky.nodestead.ui.theme.NodesteadTheme
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

/**
 * Root of the app (theme and top-level switch). Without a session the app shows onboarding (invitation link + name);
 * with a session it checks the status of the session's server on start and resume and shows the maintenance screen
 * while it is in maintenance or unavailable. Objects come from Koin, started by the entry point with [initKoin].
 */
@Composable
fun App() {
    NodesteadTheme {
        Scaffold { innerPadding ->
            val modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
            val session by koinInject<SessionStore>().session.collectAsState()
            if (session == null) {
                Onboarding(modifier)
            } else {
                ServerAwareContent(modifier)
            }
        }
    }
}

@Composable
private fun Onboarding(modifier: Modifier) {
    val viewModel = koinViewModel<OnboardingViewModel>()
    val state by viewModel.state.collectAsState()
    // after joining, the saved session switches App() to the content, so OnboardingEffect.Joined needs no handling
    OnboardingScreen(state, viewModel::onIntent, modifier)
}

@Composable
private fun ServerAwareContent(modifier: Modifier) {
    val viewModel = koinViewModel<MaintenanceViewModel>()
    // ON_RESUME is also delivered right after start, so this covers both app start and resume
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onIntent(MaintenanceIntent.Check) }

    val state by viewModel.state.collectAsState()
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
