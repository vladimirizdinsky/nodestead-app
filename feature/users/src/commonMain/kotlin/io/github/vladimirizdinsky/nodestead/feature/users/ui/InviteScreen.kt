package io.github.vladimirizdinsky.nodestead.feature.users.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.alexzhirkevich.qrose.options.QrBrush
import io.github.alexzhirkevich.qrose.options.solid
import io.github.alexzhirkevich.qrose.rememberQrCodePainter
import io.github.vladimirizdinsky.nodestead.feature.users.domain.CreatedInvitation
import io.github.vladimirizdinsky.nodestead.feature.users.domain.InvitationRole
import io.github.vladimirizdinsky.nodestead.feature.users.domain.InvitationValidity
import io.github.vladimirizdinsky.nodestead.feature.users.resources.Res
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_invite_close
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_invite_copy
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_invite_create
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_invite_expires
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_invite_hint
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_invite_new
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_invite_qr_description
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_invite_role_label
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_invite_share
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_invite_title
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_invite_validity_label
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant

private const val HALF_LUMINANCE = 0.5f

/**
 * Invite screen: role and validity → "Create invitation", then the QR code, link and expiry of the invitation.
 * Renders only [state] and sends [InviteIntent]s.
 */
@Composable
fun InviteScreen(state: InviteUiState, onIntent: (InviteIntent) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            stringResource(Res.string.users_invite_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        val invitation = state.invitation
        if (invitation == null) InviteForm(state, onIntent) else InvitationResult(invitation, onIntent)
        TextButton(onClick = { onIntent(InviteIntent.Close) }) {
            Text(stringResource(Res.string.users_invite_close))
        }
    }
}

@Composable
private fun ColumnScope.InviteForm(state: InviteUiState, onIntent: (InviteIntent) -> Unit) {
    Text(stringResource(Res.string.users_invite_role_label), style = MaterialTheme.typography.titleMedium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
        InvitationRole.entries.forEach { role ->
            FilterChip(
                selected = role == state.role,
                onClick = { onIntent(InviteIntent.RoleSelected(role)) },
                label = { Text(stringResource(roleText(role))) },
                enabled = !state.isCreating,
            )
        }
    }
    Text(stringResource(Res.string.users_invite_validity_label), style = MaterialTheme.typography.titleMedium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
        InvitationValidity.entries.forEach { validity ->
            FilterChip(
                selected = validity == state.validity,
                onClick = { onIntent(InviteIntent.ValiditySelected(validity)) },
                label = { Text(stringResource(validityText(validity))) },
                enabled = !state.isCreating,
            )
        }
    }
    state.error?.let(::inviteErrorText)?.let {
        Text(
            stringResource(it),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
        )
    }
    Button(onClick = { onIntent(InviteIntent.Create) }, enabled = !state.isCreating) {
        if (state.isCreating) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp,
            )
        } else {
            Text(stringResource(Res.string.users_invite_create))
        }
    }
}

@Composable
private fun InvitationResult(invitation: CreatedInvitation, onIntent: (InviteIntent) -> Unit) {
    QrCode(invitation.link)
    Text(
        stringResource(Res.string.users_invite_expires, expiryTime(invitation.expiresAt)),
        style = MaterialTheme.typography.titleMedium,
    )
    SelectionContainer {
        Text(invitation.link, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
    }
    Text(
        stringResource(Res.string.users_invite_hint),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { onIntent(InviteIntent.CopyLink) }) {
            Text(stringResource(Res.string.users_invite_copy))
        }
        Button(onClick = { onIntent(InviteIntent.ShareLink) }) {
            Text(stringResource(Res.string.users_invite_share))
        }
    }
    TextButton(onClick = { onIntent(InviteIntent.NewInvitation) }) {
        Text(stringResource(Res.string.users_invite_new))
    }
}

/** QR code of [link], always dark on light (inverted codes are not readable by every scanner). */
@Composable
private fun QrCode(link: String) {
    val colors = MaterialTheme.colorScheme
    val lightSurface = colors.surface.luminance() > HALF_LUMINANCE
    val background = if (lightSurface) colors.surface else colors.inverseSurface
    val foreground = if (lightSurface) colors.onSurface else colors.inverseOnSurface
    val painter = rememberQrCodePainter(link, foreground) { colors { dark = QrBrush.solid(foreground) } }
    Box(
        modifier = Modifier
            .background(background, MaterialTheme.shapes.medium)
            .padding(16.dp),
    ) {
        Image(
            painter = painter,
            contentDescription = stringResource(Res.string.users_invite_qr_description),
            modifier = Modifier.size(240.dp),
        )
    }
}

@Preview
@Composable
private fun InviteScreenFormPreview() {
    MaterialTheme {
        InviteScreen(InviteUiState(role = InvitationRole.Visitor), onIntent = {})
    }
}

@Preview
@Composable
private fun InviteScreenResultPreview() {
    MaterialTheme {
        InviteScreen(
            InviteUiState(
                invitation = CreatedInvitation(
                    link = "https://home.example/invite/abc",
                    expiresAt = Instant.parse("2026-12-18T12:00:00Z"),
                ),
            ),
            onIntent = {},
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
