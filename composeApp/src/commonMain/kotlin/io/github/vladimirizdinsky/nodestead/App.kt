package io.github.vladimirizdinsky.nodestead

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.vladimirizdinsky.nodestead.composeapp.resources.Res
import io.github.vladimirizdinsky.nodestead.composeapp.resources.app_invite
import io.github.vladimirizdinsky.nodestead.composeapp.resources.app_title
import io.github.vladimirizdinsky.nodestead.feature.maintenance.ui.MaintenanceRoute
import io.github.vladimirizdinsky.nodestead.feature.onboarding.ui.OnboardingRoute
import io.github.vladimirizdinsky.nodestead.feature.users.ui.UsersRoute
import io.github.vladimirizdinsky.nodestead.ui.theme.NodesteadTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Root of the app: the theme and a switch between the feature routes chosen by [AppViewModel] – onboarding without
 * a session, otherwise the content (or, for an admin, the invite screen) behind the maintenance check. Each route
 * wires its own feature; objects come from Koin, started by the entry point with [initKoin]. [deepLinks] are the URIs
 * the platform opened the app with (e.g. `nodestead://invite?link=…`); each one is sent to [AppViewModel] once.
 */
@Composable
fun App(deepLinks: Flow<String> = emptyFlow()) {
    NodesteadTheme {
        Scaffold { innerPadding ->
            val modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
            val viewModel = koinViewModel<AppViewModel>()
            val state by viewModel.state.collectAsStateWithLifecycle()
            LaunchedEffect(viewModel, deepLinks) {
                deepLinks.collect { viewModel.onIntent(AppIntent.DeepLinkOpened(it)) }
            }
            when (state.screen) {
                AppScreen.NeedsOnboarding -> OnboardingRoute(
                    modifier = modifier,
                    onJoined = { viewModel.onIntent(AppIntent.OnboardingJoined) },
                    onCancelled = { viewModel.onIntent(AppIntent.OnboardingCancelled) },
                )
                AppScreen.Ready -> MaintenanceRoute(modifier) {
                    Content(state.canInvite, onInvite = { viewModel.onIntent(AppIntent.OpenInvite) }, it)
                }
                AppScreen.Invite -> MaintenanceRoute(modifier) {
                    UsersRoute(onClose = { viewModel.onIntent(AppIntent.CloseInvite) }, modifier = it)
                }
            }
            if (state.invitationToConfirm != null) ReplaceSessionDialog(viewModel::onIntent)
        }
    }
}

@Composable
private fun Content(canInvite: Boolean, onInvite: () -> Unit, modifier: Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(Res.string.app_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        if (canInvite) {
            Button(onClick = onInvite) { Text(stringResource(Res.string.app_invite)) }
        }
    }
}
