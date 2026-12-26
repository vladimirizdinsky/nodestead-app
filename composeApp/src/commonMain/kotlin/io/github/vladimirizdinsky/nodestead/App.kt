package io.github.vladimirizdinsky.nodestead

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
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
import io.github.vladimirizdinsky.nodestead.composeapp.resources.app_users
import io.github.vladimirizdinsky.nodestead.composeapp.resources.app_title
import io.github.vladimirizdinsky.nodestead.core.ui.theme.NodesteadTheme
import io.github.vladimirizdinsky.nodestead.feature.maintenance.ui.MaintenanceRoute
import io.github.vladimirizdinsky.nodestead.feature.onboarding.ui.OnboardingRoute
import io.github.vladimirizdinsky.nodestead.feature.users.ui.UsersRoute
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Root of the app: the theme and a switch between the feature routes chosen by [AppViewModel] – onboarding without
 * a session, otherwise the content (or, for an admin, the users screen) behind the maintenance check. Each route
 * wires its own feature; objects come from Koin, started by the entry point with [initKoin]. [deepLinks] are the URIs
 * the platform opened the app with (e.g. `nodestead://invite?link=…`); each one is sent to [AppViewModel] once.
 */
@Composable
fun App(deepLinks: Flow<String> = emptyFlow()) {
    NodesteadTheme {
        Scaffold { innerPadding ->
            // consumed, so a feature applying the keyboard insets (imePadding) does not add the system bars again
            val modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
            val viewModel = koinViewModel<AppViewModel>()
            val state by viewModel.state.collectAsStateWithLifecycle()
            LaunchedEffect(viewModel, deepLinks) {
                deepLinks.collect { viewModel.onIntent(AppIntent.DeepLinkOpened(it)) }
            }
            when (state.screen) {
                // draws behind the system bars (the full-screen scanner) and applies their insets itself
                AppScreen.NeedsOnboarding -> OnboardingRoute(
                    modifier = Modifier.fillMaxSize(),
                    onJoined = { viewModel.onIntent(AppIntent.OnboardingJoined) },
                    onCancelled = { viewModel.onIntent(AppIntent.OnboardingCancelled) },
                )
                AppScreen.Ready -> MaintenanceRoute(modifier) {
                    Content(state.canManageUsers, onOpenUsers = { viewModel.onIntent(AppIntent.OpenUsers) }, it)
                }
                AppScreen.Users -> MaintenanceRoute(modifier) {
                    UsersRoute(onClose = { viewModel.onIntent(AppIntent.CloseUsers) }, modifier = it)
                }
            }
            if (state.invitationToConfirm != null) ReplaceSessionDialog(viewModel::onIntent)
        }
    }
}

@Composable
private fun Content(canManageUsers: Boolean, onOpenUsers: () -> Unit, modifier: Modifier) {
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
        if (canManageUsers) {
            Button(onClick = onOpenUsers) { Text(stringResource(Res.string.app_users)) }
        }
    }
}
