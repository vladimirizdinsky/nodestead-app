package io.github.vladimirizdinsky.nodestead.feature.users.ui

import io.github.vladimirizdinsky.nodestead.feature.users.domain.CreateInvitationResult
import io.github.vladimirizdinsky.nodestead.feature.users.domain.CreatedInvitation
import io.github.vladimirizdinsky.nodestead.feature.users.domain.InvitationRole
import io.github.vladimirizdinsky.nodestead.feature.users.domain.InvitationValidity

/**
 * Everything the invite screen renders: the form ([role], [validity]) or, once created, the [invitation];
 * [error] is the result of the last failed attempt.
 */
data class InviteUiState(
    val role: InvitationRole = InvitationRole.User,
    val validity: InvitationValidity = InvitationValidity.DEFAULT,
    val isCreating: Boolean = false,
    val invitation: CreatedInvitation? = null,
    val error: CreateInvitationResult? = null,
)

/** User intents sent to [InviteViewModel.onIntent]. */
sealed interface InviteIntent {
    data class RoleSelected(val role: InvitationRole) : InviteIntent

    data class ValiditySelected(val validity: InvitationValidity) : InviteIntent

    /** Create the invitation for the selected role and validity. */
    data object Create : InviteIntent

    /** Copy the link of the created invitation. */
    data object CopyLink : InviteIntent

    /** Share the link of the created invitation. */
    data object ShareLink : InviteIntent

    /** Leave the created invitation and show the form again. */
    data object NewInvitation : InviteIntent

    /** Leave the invite screen. */
    data object Close : InviteIntent
}

/** One-off events of [InviteViewModel]. */
sealed interface InviteEffect {
    /** Put [link] on the clipboard. */
    data class CopyLink(val link: String) : InviteEffect {
        override fun toString(): String = "CopyLink(link=***)"
    }

    /** Open the platform share sheet with [link]. */
    data class ShareLink(val link: String) : InviteEffect {
        override fun toString(): String = "ShareLink(link=***)"
    }

    /** The screen was closed. */
    data object Closed : InviteEffect
}
