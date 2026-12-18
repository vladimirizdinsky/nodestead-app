package io.github.vladimirizdinsky.nodestead.feature.users.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboard
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import org.koin.compose.viewmodel.koinViewModel

/**
 * Stateful entry of `feature:users` (admins only – the app shell does not show it to other roles): connects
 * [InviteViewModel] to the stateless [InviteScreen], copies / shares the link and calls [onClose] when the screen is
 * closed (also by the system back).
 */
@Composable
fun UsersRoute(onClose: () -> Unit, modifier: Modifier = Modifier) {
    val viewModel = koinViewModel<InviteViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val clipboard = LocalClipboard.current
    val shareText = rememberShareText()
    val currentOnClose by rememberUpdatedState(onClose)
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is InviteEffect.CopyLink -> clipboard.setClipEntry(plainTextClipEntry(effect.link))
                is InviteEffect.ShareLink -> shareText(effect.link)
                InviteEffect.Closed -> currentOnClose()
            }
        }
    }
    // system back (Android) does the same as "Close" instead of leaving the app
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        onBackCompleted = { viewModel.onIntent(InviteIntent.Close) },
    )
    InviteScreen(state, viewModel::onIntent, modifier)
}
