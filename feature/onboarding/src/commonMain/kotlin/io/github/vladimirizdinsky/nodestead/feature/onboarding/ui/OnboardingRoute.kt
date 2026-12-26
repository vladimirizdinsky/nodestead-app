package io.github.vladimirizdinsky.nodestead.feature.onboarding.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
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
 * on `ON_RESUME` (e.g. back from the system settings), so a granted access continues the join. After a scan it focuses
 * the name field and opens the keyboard once the form is shown again.
 */
@Composable
fun OnboardingRoute(modifier: Modifier = Modifier, onJoined: () -> Unit = {}, onCancelled: () -> Unit = {}) {
    val viewModel = koinViewModel<OnboardingViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnJoined by rememberUpdatedState(onJoined)
    val currentOnCancelled by rememberUpdatedState(onCancelled)
    val nameFocusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    var focusNamePending by remember { mutableStateOf(false) }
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
                OnboardingEffect.FocusName -> focusNamePending = true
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
    OnboardingScreen(state, viewModel::onIntent, modifier, nameFocusRequester)
    // runs after the composition that replaced the scanner by the form, so the name field is attached
    LaunchedEffect(focusNamePending, state.isScanning) {
        if (focusNamePending && !state.isScanning) {
            focusNamePending = false
            nameFocusRequester.requestFocus()
            keyboard?.show()
        }
    }
}
