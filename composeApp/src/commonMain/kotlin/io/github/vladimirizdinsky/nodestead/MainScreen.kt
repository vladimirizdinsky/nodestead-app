package io.github.vladimirizdinsky.nodestead

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.vladimirizdinsky.nodestead.composeapp.resources.Res
import io.github.vladimirizdinsky.nodestead.composeapp.resources.app_users
import io.github.vladimirizdinsky.nodestead.composeapp.resources.devices_empty_text
import io.github.vladimirizdinsky.nodestead.composeapp.resources.devices_empty_title
import io.github.vladimirizdinsky.nodestead.composeapp.resources.ic_heat
import io.github.vladimirizdinsky.nodestead.composeapp.resources.ic_menu
import io.github.vladimirizdinsky.nodestead.composeapp.resources.tab_devices
import io.github.vladimirizdinsky.nodestead.composeapp.resources.tab_more
import io.github.vladimirizdinsky.nodestead.core.ui.components.EmptyState
import io.github.vladimirizdinsky.nodestead.core.ui.components.NodesteadNavigationBar
import io.github.vladimirizdinsky.nodestead.core.ui.components.NodesteadNavigationBarItem
import io.github.vladimirizdinsky.nodestead.core.ui.components.NodesteadTopBar
import io.github.vladimirizdinsky.nodestead.core.ui.components.TonalButton
import io.github.vladimirizdinsky.nodestead.core.ui.theme.NodesteadTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val TAB_CONTENT_PADDING = 16.dp

private val AppTab.label: StringResource
    get() = when (this) {
        AppTab.Devices -> Res.string.tab_devices
        AppTab.More -> Res.string.tab_more
    }

private val AppTab.icon: DrawableResource
    get() = when (this) {
        AppTab.Devices -> Res.drawable.ic_heat
        AppTab.More -> Res.drawable.ic_menu
    }

/**
 * The main screen with a session: the top bar of the [selectedTab], its content and the bottom bar with the tabs.
 * Draws behind the system bars – the top bar and the bottom bar apply their insets, so the parent must not.
 */
@Composable
internal fun MainScreen(
    selectedTab: AppTab,
    canManageUsers: Boolean,
    onIntent: (AppIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = { NodesteadTopBar(title = stringResource(selectedTab.label)) },
        bottomBar = {
            NodesteadNavigationBar {
                AppTab.entries.forEach { tab ->
                    NodesteadNavigationBarItem(
                        selected = tab == selectedTab,
                        onClick = { onIntent(AppIntent.TabSelected(tab)) },
                        icon = painterResource(tab.icon),
                        label = stringResource(tab.label),
                    )
                }
            }
        },
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding)
        when (selectedTab) {
            AppTab.Devices -> EmptyState(
                title = stringResource(Res.string.devices_empty_title),
                text = stringResource(Res.string.devices_empty_text),
                modifier = contentModifier,
            )
            AppTab.More -> MoreTab(canManageUsers, onIntent, contentModifier)
        }
    }
}

/** For now only the entry to the users screen, for an admin. */
@Composable
private fun MoreTab(canManageUsers: Boolean, onIntent: (AppIntent) -> Unit, modifier: Modifier) {
    Column(
        modifier
            .verticalScroll(rememberScrollState())
            .padding(TAB_CONTENT_PADDING),
    ) {
        if (canManageUsers) {
            TonalButton(
                text = stringResource(Res.string.app_users),
                onClick = { onIntent(AppIntent.OpenUsers) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Preview
@Composable
private fun MainScreenDevicesPreview() {
    NodesteadTheme { MainScreen(AppTab.Devices, canManageUsers = true, onIntent = {}) }
}

@Preview
@Composable
private fun MainScreenMoreDarkPreview() {
    NodesteadTheme(darkTheme = true) { MainScreen(AppTab.More, canManageUsers = true, onIntent = {}) }
}
