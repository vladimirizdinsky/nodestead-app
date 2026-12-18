package io.github.vladimirizdinsky.nodestead.feature.onboarding.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

/** Stateful entry of `feature:onboarding`: connects [OnboardingViewModel] to the stateless [OnboardingScreen]. */
@Composable
fun OnboardingRoute(modifier: Modifier = Modifier) {
    val viewModel = koinViewModel<OnboardingViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    // after joining, the saved session switches the app to its content, so OnboardingEffect.Joined needs no handling
    OnboardingScreen(state, viewModel::onIntent, modifier)
}
