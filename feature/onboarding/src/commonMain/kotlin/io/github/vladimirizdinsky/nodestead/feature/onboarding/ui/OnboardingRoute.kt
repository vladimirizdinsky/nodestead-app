package io.github.vladimirizdinsky.nodestead.feature.onboarding.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.vladimirizdinsky.nodestead.core.localnetwork.LocalNetworkAccess
import io.github.vladimirizdinsky.nodestead.core.localnetwork.rememberLocalNetworkPermission
import org.koin.compose.viewmodel.koinViewModel

/**
 * Stateful entry of `feature:onboarding`: connects [OnboardingViewModel] to the stateless [OnboardingScreen] and
 * reports a successful join ([onJoined]) and leaving onboarding with the current session kept ([onCancelled]).
 * It checks / requests the local network access a join to a local server needs and, after a denial, checks it again
 * on `ON_RESUME` (e.g. back from the system settings), so a granted access continues the join.
 */
@Composable
fun OnboardingRoute(modifier: Modifier = Modifier, onJoined: () -> Unit = {}, onCancelled: () -> Unit = {}) {
    val viewModel = koinViewModel<OnboardingViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnJoined by rememberUpdatedState(onJoined)
    val currentOnCancelled by rememberUpdatedState(onCancelled)
    val localNetwork = rememberLocalNetworkPermission { access ->
        viewModel.onIntent(OnboardingIntent.LocalNetworkAccessResult(access))
    }
    LaunchedEffect(viewModel, localNetwork) {
        viewModel.effects.collect { effect ->
            when (effect) {
                OnboardingEffect.Joined -> currentOnJoined()
                OnboardingEffect.Cancelled -> currentOnCancelled()
                // reports Granted right away when the access is already allowed (always on Android < 17 and iOS)
                OnboardingEffect.CheckLocalNetworkAccess -> localNetwork.request()
                OnboardingEffect.OpenLocalNetworkSettings -> localNetwork.openSettings()
            }
        }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        val denied = state.localNetworkAccess == LocalNetworkAccessStatus.Denied ||
            state.localNetworkAccess == LocalNetworkAccessStatus.PermanentlyDenied
        if (denied && localNetwork.isGranted) {
            viewModel.onIntent(OnboardingIntent.LocalNetworkAccessResult(LocalNetworkAccess.Granted))
        }
    }
    OnboardingScreen(state, viewModel::onIntent, modifier)
}
