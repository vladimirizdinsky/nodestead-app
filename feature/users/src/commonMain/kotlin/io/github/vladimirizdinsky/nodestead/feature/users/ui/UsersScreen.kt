package io.github.vladimirizdinsky.nodestead.feature.users.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.vladimirizdinsky.nodestead.core.ui.theme.NodesteadTheme
import io.github.vladimirizdinsky.nodestead.feature.users.domain.InvitationRole
import io.github.vladimirizdinsky.nodestead.feature.users.domain.ManagedUser
import io.github.vladimirizdinsky.nodestead.feature.users.domain.UsersError
import io.github.vladimirizdinsky.nodestead.feature.users.resources.Res
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_error_server_unavailable
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_error_server_unreachable
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_error_unexpected
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_list_add
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_list_close
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_list_forbidden
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_list_invitations
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_list_retry
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_list_revoke
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_list_title
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_list_you
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_revoke_cancel
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_revoke_invitation
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_revoke_member
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_revoke_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant

/** Text shown for a failed request about users. */
internal fun usersErrorText(error: UsersError): StringResource = when (error) {
    UsersError.Forbidden -> Res.string.users_list_forbidden
    UsersError.ServerUnavailable -> Res.string.users_error_server_unavailable
    UsersError.ServerUnreachable -> Res.string.users_error_server_unreachable
    UsersError.Unexpected -> Res.string.users_error_unexpected
}

/**
 * Users screen: the users (name, role; the own account marked instead of revocable) and the pending invitations
 * (role, expiry), each with "Revoke" behind a confirmation. Renders only [state] and sends [UsersIntent]s.
 */
@Composable
fun UsersScreen(state: UsersUiState, onIntent: (UsersIntent) -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Text(
                stringResource(Res.string.users_list_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        items(state.members, key = { it.id }) { member ->
            UserRow(member.name, stringResource(roleText(member.role))) {
                if (member.isSelf) {
                    Text(stringResource(Res.string.users_list_you), color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    RevokeButton { onIntent(UsersIntent.RevokeRequested(member)) }
                }
            }
        }
        if (state.invitations.isNotEmpty()) {
            item {
                Text(stringResource(Res.string.users_list_invitations), style = MaterialTheme.typography.titleMedium)
            }
        }
        items(state.invitations, key = { it.id }) { invitation ->
            val expiry = expiryText(invitation.expiresAt)
            UserRow(stringResource(roleText(invitation.role)), stringResource(expiry.text, expiry.time)) {
                RevokeButton { onIntent(UsersIntent.RevokeRequested(invitation)) }
            }
        }
        if (state.isLoading) item { CircularProgressIndicator() }
        state.loadError?.let { error ->
            item { ErrorText(error) }
            item {
                OutlinedButton(onClick = { onIntent(UsersIntent.Refresh) }) {
                    Text(stringResource(Res.string.users_list_retry))
                }
            }
        }
        item {
            Button(onClick = { onIntent(UsersIntent.AddUser) }) { Text(stringResource(Res.string.users_list_add)) }
        }
        item {
            TextButton(onClick = { onIntent(UsersIntent.Close) }) { Text(stringResource(Res.string.users_list_close)) }
        }
    }
    state.userToRevoke?.let { RevokeDialog(it, state, onIntent) }
}

@Composable
private fun UserRow(title: String, subtitle: String, action: @Composable () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        action()
    }
}

@Composable
private fun RevokeButton(onClick: () -> Unit) {
    TextButton(onClick = onClick) {
        Text(stringResource(Res.string.users_list_revoke), color = MaterialTheme.colorScheme.error)
    }
}

@Composable
private fun ErrorText(error: UsersError) {
    Text(
        stringResource(usersErrorText(error)),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.error,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun RevokeDialog(user: ManagedUser, state: UsersUiState, onIntent: (UsersIntent) -> Unit) {
    AlertDialog(
        onDismissRequest = { onIntent(UsersIntent.RevokeDismissed) },
        title = { Text(stringResource(Res.string.users_revoke_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    when (user) {
                        is ManagedUser.Member -> stringResource(Res.string.users_revoke_member, user.name)
                        is ManagedUser.PendingInvitation -> stringResource(Res.string.users_revoke_invitation)
                    },
                )
                state.revokeError?.let { ErrorText(it) }
            }
        },
        confirmButton = {
            TextButton(onClick = { onIntent(UsersIntent.RevokeConfirmed) }, enabled = !state.isRevoking) {
                Text(stringResource(Res.string.users_list_revoke), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = { onIntent(UsersIntent.RevokeDismissed) }, enabled = !state.isRevoking) {
                Text(stringResource(Res.string.users_revoke_cancel))
            }
        },
    )
}

@Preview
@Composable
private fun UsersScreenPreview() {
    NodesteadTheme {
        UsersScreen(
            UsersUiState(
                users = listOf(
                    ManagedUser.Member("u1", "Alex", InvitationRole.Admin, isSelf = true),
                    ManagedUser.Member("u2", "Sam", InvitationRole.User),
                    ManagedUser.PendingInvitation("u3", InvitationRole.Visitor, Instant.parse("2026-12-18T12:00:00Z")),
                ),
            ),
            onIntent = {},
        )
    }
}
