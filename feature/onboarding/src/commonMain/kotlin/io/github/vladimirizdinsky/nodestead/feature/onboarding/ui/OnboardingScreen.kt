package io.github.vladimirizdinsky.nodestead.feature.onboarding.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.vladimirizdinsky.nodestead.core.ui.theme.NodesteadTheme
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.JoinResult
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.MAX_NAME_LENGTH
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.Res
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_camera_denied
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_cancel
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_intro
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_join
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_link_label
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_local_network_allow
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_local_network_denied
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_local_network_open_settings
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_local_network_permanently_denied
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_name_label
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_scan_cancel
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_scan_qr
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_title
import org.jetbrains.compose.resources.stringResource

/**
 * Onboarding form: invitation link (pasted or scanned) → name → "Join". Renders only [state] and sends
 * [OnboardingIntent]s. The form scrolls above the on-screen keyboard (the app shell has already applied and consumed
 * the system bar insets), so every element stays reachable; when everything fits, it is vertically centered.
 */
@Composable
fun OnboardingScreen(state: OnboardingUiState, onIntent: (OnboardingIntent) -> Unit, modifier: Modifier = Modifier) {
    val error = state.error
    val errorMessage = error?.let(::joinErrorText)?.let { text ->
        if (error == JoinResult.InvalidName) stringResource(text, MAX_NAME_LENGTH) else stringResource(text)
    }
    val linkError = errorMessage?.takeIf { error is JoinResult.InvalidLink }
    val nameError = errorMessage?.takeIf { error == JoinResult.InvalidName }
    val otherError = errorMessage?.takeIf { linkError == null && nameError == null }
    val keyboard = LocalSoftwareKeyboardController.current
    val onNameDone = {
        keyboard?.hide()
        nameDoneIntent(state)?.let(onIntent)
    }
    BoxWithConstraints(modifier = modifier.fillMaxSize().imePadding()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                // at least the visible height, so content that fits stays centered
                .heightIn(min = maxHeight)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                stringResource(Res.string.onboarding_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                stringResource(Res.string.onboarding_intro),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            OutlinedTextField(
                value = state.link,
                onValueChange = { onIntent(OnboardingIntent.LinkChanged(it)) },
                label = { Text(stringResource(Res.string.onboarding_link_label)) },
                isError = linkError != null,
                supportingText = linkError?.let { { Text(it) } },
                singleLine = true,
                enabled = !state.isJoining,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )
            QrScanSection(state, onIntent)
            OutlinedTextField(
                value = state.name,
                onValueChange = { onIntent(OnboardingIntent.NameChanged(it)) },
                label = { Text(stringResource(Res.string.onboarding_name_label)) },
                isError = nameError != null,
                supportingText = nameError?.let { { Text(it) } },
                singleLine = true,
                enabled = !state.isJoining,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onNameDone() }),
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
            LocalNetworkAccessSection(state.localNetworkAccess, onIntent)
            Button(onClick = { onIntent(OnboardingIntent.Join) }, enabled = state.canJoin) {
                if (state.isJoining || state.localNetworkAccess == LocalNetworkAccessStatus.Requesting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text(stringResource(Res.string.onboarding_join))
                }
            }
            if (state.canCancel) {
                TextButton(onClick = { onIntent(OnboardingIntent.Cancel) }, enabled = !state.isJoining) {
                    Text(stringResource(Res.string.onboarding_cancel))
                }
            }
        }
    }
}

/** What "Done" in the name field sends besides hiding the keyboard: "Join" when the form can be sent. */
internal fun nameDoneIntent(state: OnboardingUiState): OnboardingIntent? =
    OnboardingIntent.Join.takeIf { state.canJoin }

/** "Scan QR code" button, or the camera with "Cancel" while scanning; explains a denied camera permission. */
@Composable
private fun QrScanSection(state: OnboardingUiState, onIntent: (OnboardingIntent) -> Unit) {
    if (state.isScanning) {
        QrScanner(
            onScanned = { onIntent(OnboardingIntent.QrCodeScanned(it)) },
            onPermissionDenied = { onIntent(OnboardingIntent.CameraPermissionDenied) },
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(MaterialTheme.shapes.medium),
        )
        TextButton(onClick = { onIntent(OnboardingIntent.CancelScan) }) {
            Text(stringResource(Res.string.onboarding_scan_cancel))
        }
    } else {
        OutlinedButton(onClick = { onIntent(OnboardingIntent.ScanQrCode) }, enabled = !state.isJoining) {
            Text(stringResource(Res.string.onboarding_scan_qr))
        }
        if (state.isCameraDenied) {
            Text(
                stringResource(Res.string.onboarding_camera_denied),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/**
 * Explains a denied local network access: "Allow access" asks again (a new join), after a permanent denial the button
 * opens the app's system settings.
 */
@Composable
private fun LocalNetworkAccessSection(status: LocalNetworkAccessStatus, onIntent: (OnboardingIntent) -> Unit) {
    val permanently = when (status) {
        LocalNetworkAccessStatus.Denied -> false
        LocalNetworkAccessStatus.PermanentlyDenied -> true
        LocalNetworkAccessStatus.None, LocalNetworkAccessStatus.Requesting -> return
    }
    Text(
        stringResource(
            if (permanently) {
                Res.string.onboarding_local_network_permanently_denied
            } else {
                Res.string.onboarding_local_network_denied
            },
        ),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.error,
        textAlign = TextAlign.Center,
    )
    if (permanently) {
        OutlinedButton(onClick = { onIntent(OnboardingIntent.OpenLocalNetworkSettings) }) {
            Text(stringResource(Res.string.onboarding_local_network_open_settings))
        }
    } else {
        OutlinedButton(onClick = { onIntent(OnboardingIntent.Join) }) {
            Text(stringResource(Res.string.onboarding_local_network_allow))
        }
    }
}

@Preview
@Composable
private fun OnboardingScreenPreview() {
    NodesteadTheme {
        OnboardingScreen(
            OnboardingUiState(
                link = "https://home.example/invite/abc",
                name = "Alex",
                error = JoinResult.InvitationExpired,
                canCancel = true,
            ),
            onIntent = {},
        )
    }
}

@Preview
@Composable
private fun OnboardingScreenLocalNetworkDeniedPreview() {
    NodesteadTheme {
        OnboardingScreen(
            OnboardingUiState(
                link = "http://192.168.1.20:8080/invite/abc",
                name = "Alex",
                localNetworkAccess = LocalNetworkAccessStatus.PermanentlyDenied,
            ),
            onIntent = {},
        )
    }
}
