package io.github.vladimirizdinsky.nodestead.feature.onboarding.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

/**
 * Stateful entry of `feature:onboarding`: connects [OnboardingViewModel] to the stateless [OnboardingScreen] and
 * reports a successful join ([onJoined]) and leaving onboarding with the current session kept ([onCancelled]).
 */
@Composable
fun OnboardingRoute(modifier: Modifier = Modifier, onJoined: () -> Unit = {}, onCancelled: () -> Unit = {}) {
    val viewModel = koinViewModel<OnboardingViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnJoined by rememberUpdatedState(onJoined)
    val currentOnCancelled by rememberUpdatedState(onCancelled)
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                OnboardingEffect.Joined -> currentOnJoined()
                OnboardingEffect.Cancelled -> currentOnCancelled()
            }
        }
    }
    OnboardingScreen(state, viewModel::onIntent, modifier)
}
