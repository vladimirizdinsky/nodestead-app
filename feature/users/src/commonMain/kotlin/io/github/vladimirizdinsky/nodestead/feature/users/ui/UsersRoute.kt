package io.github.vladimirizdinsky.nodestead.feature.users.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboard
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

/**
 * Stateful entry of `feature:users` (admins only – the app shell does not show it to other roles): connects
 * [InviteViewModel] to the stateless [InviteScreen], copies / shares the link and calls [onClose] when the screen is
 * closed.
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
    InviteScreen(state, viewModel::onIntent, modifier)
}
