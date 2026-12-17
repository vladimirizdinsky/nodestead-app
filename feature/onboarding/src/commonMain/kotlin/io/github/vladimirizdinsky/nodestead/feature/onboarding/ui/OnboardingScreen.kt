package io.github.vladimirizdinsky.nodestead.feature.onboarding.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.InvitationLinkError
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.JoinResult

private const val TITLE = "Welcome to Nodestead"
private const val INTRO = "Paste the invitation link you received and enter your name."
private const val LINK_LABEL = "Invitation link"
private const val NAME_LABEL = "Your name"
private const val JOIN = "Join"

/** Onboarding form: invitation link → name → "Join". Renders only [state] and sends [OnboardingIntent]s. */
@Composable
fun OnboardingScreen(state: OnboardingUiState, onIntent: (OnboardingIntent) -> Unit, modifier: Modifier = Modifier) {
    val linkError = (state.error as? JoinResult.InvalidLink)?.let { linkErrorMessage(it.error) }
    val nameError = if (state.error == JoinResult.InvalidName) NAME_ERROR else null
    val otherError = state.error?.takeIf { linkError == null && nameError == null }?.let(::joinErrorMessage)
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(TITLE, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        Text(
            INTRO,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        OutlinedTextField(
            value = state.link,
            onValueChange = { onIntent(OnboardingIntent.LinkChanged(it)) },
            label = { Text(LINK_LABEL) },
            isError = linkError != null,
            supportingText = linkError?.let { { Text(it) } },
            singleLine = true,
            enabled = !state.isJoining,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = state.name,
            onValueChange = { onIntent(OnboardingIntent.NameChanged(it)) },
            label = { Text(NAME_LABEL) },
            isError = nameError != null,
            supportingText = nameError?.let { { Text(it) } },
            singleLine = true,
            enabled = !state.isJoining,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            modifier = Modifier.fillMaxWidth(),
        )
        otherError?.let {
            Text(
                it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
            )
        }
        Button(onClick = { onIntent(OnboardingIntent.Join) }, enabled = state.canJoin) {
            if (state.isJoining) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp,
                )
            } else {
                Text(JOIN)
            }
        }
    }
}

private const val NAME_ERROR = "Enter a name of 1–40 characters."

private fun linkErrorMessage(error: InvitationLinkError): String = when (error) {
    InvitationLinkError.Malformed -> "This is not an invitation link (https://<server>/invite/<code>)."
    InvitationLinkError.InsecureHttp -> "A public server must use https:// – plain http:// is only for local addresses."
}

private fun joinErrorMessage(error: JoinResult): String = when (error) {
    JoinResult.InvitationNotFound -> "This invitation is not valid. It may have expired – ask for a new one."
    JoinResult.InvitationExpired -> "This invitation has expired or was already used – ask for a new one."
    JoinResult.TooManyAttempts -> "Too many attempts. Please wait a moment and try again."
    JoinResult.ServerUnavailable -> "The server is in maintenance. Please try again later."
    JoinResult.ServerUnreachable -> "The server could not be reached. Check the link and your network."
    else -> "Something went wrong. Please try again."
}

@Preview
@Composable
private fun OnboardingScreenPreview() {
    MaterialTheme {
        OnboardingScreen(
            OnboardingUiState(
                link = "https://home.example/invite/abc",
                name = "Alex",
                error = JoinResult.InvitationExpired,
            ),
            onIntent = {},
        )
    }
}
