package io.github.vladimirizdinsky.nodestead.feature.onboarding.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.JoinResult
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.MAX_NAME_LENGTH
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.Res
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_camera_denied
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_cancel
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_intro
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_join
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_link_label
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_name_label
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_scan_cancel
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_scan_qr
import io.github.vladimirizdinsky.nodestead.feature.onboarding.resources.onboarding_title
import org.jetbrains.compose.resources.stringResource

/**
 * Onboarding form: invitation link (pasted or scanned) → name → "Join". Renders only [state] and sends
 * [OnboardingIntent]s.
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
    Column(
        modifier = modifier
            .fillMaxSize()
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

@Preview
@Composable
private fun OnboardingScreenPreview() {
    MaterialTheme {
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
