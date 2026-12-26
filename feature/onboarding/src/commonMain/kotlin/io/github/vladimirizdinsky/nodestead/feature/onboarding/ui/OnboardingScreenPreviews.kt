package io.github.vladimirizdinsky.nodestead.feature.onboarding.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.vladimirizdinsky.nodestead.core.ui.theme.NodesteadTheme
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.JoinResult

/** Renders the onboarding form for [state] once in the light and once in the dark theme. */
@Composable
private fun PreviewInThemes(state: OnboardingUiState) {
    Column {
        listOf(false, true).forEach { darkTheme ->
            NodesteadTheme(darkTheme = darkTheme) {
                OnboardingScreen(state, onIntent = {}, modifier = Modifier.height(900.dp))
            }
        }
    }
}

@Preview
@Composable
private fun OnboardingScreenPreview() {
    PreviewInThemes(OnboardingUiState(canCancel = true))
}

@Preview
@Composable
private fun OnboardingScreenErrorPreview() {
    PreviewInThemes(
        OnboardingUiState(
            link = "https://home.example/invite/abc",
            name = "Alex",
            error = JoinResult.InvitationExpired,
        ),
    )
}

@Preview
@Composable
private fun OnboardingScreenLocalNetworkDeniedPreview() {
    PreviewInThemes(
        OnboardingUiState(
            link = "http://nodestead.local:8080/invite/abc",
            name = "Alex",
            localNetworkAccess = LocalNetworkAccessStatus.Denied,
        ),
    )
}

@Preview
@Composable
private fun OnboardingScreenLocalNetworkPermanentlyDeniedPreview() {
    PreviewInThemes(
        OnboardingUiState(
            link = "http://nodestead.local:8080/invite/abc",
            name = "Alex",
            localNetworkAccess = LocalNetworkAccessStatus.PermanentlyDenied,
        ),
    )
}
