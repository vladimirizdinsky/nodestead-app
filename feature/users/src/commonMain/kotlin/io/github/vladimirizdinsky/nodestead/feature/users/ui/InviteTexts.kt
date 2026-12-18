package io.github.vladimirizdinsky.nodestead.feature.users.ui

import io.github.vladimirizdinsky.nodestead.feature.users.domain.CreateInvitationResult
import io.github.vladimirizdinsky.nodestead.feature.users.domain.InvitationRole
import io.github.vladimirizdinsky.nodestead.feature.users.domain.InvitationValidity
import io.github.vladimirizdinsky.nodestead.feature.users.resources.Res
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_error_forbidden
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_error_server_unavailable
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_error_server_unreachable
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_error_unexpected
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_role_admin
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_role_user
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_role_visitor
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_validity_12h
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_validity_15m
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_validity_1h
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_validity_3h
import io.github.vladimirizdinsky.nodestead.feature.users.resources.users_validity_6h
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.StringResource
import kotlin.time.Instant

/** Label of a [role] option. */
internal fun roleText(role: InvitationRole): StringResource = when (role) {
    InvitationRole.Admin -> Res.string.users_role_admin
    InvitationRole.User -> Res.string.users_role_user
    InvitationRole.Visitor -> Res.string.users_role_visitor
}

/** Label of a [validity] option. */
internal fun validityText(validity: InvitationValidity): StringResource = when (validity) {
    InvitationValidity.FifteenMinutes -> Res.string.users_validity_15m
    InvitationValidity.OneHour -> Res.string.users_validity_1h
    InvitationValidity.ThreeHours -> Res.string.users_validity_3h
    InvitationValidity.SixHours -> Res.string.users_validity_6h
    InvitationValidity.TwelveHours -> Res.string.users_validity_12h
}

/** Text shown for a failed request, or `null` for [CreateInvitationResult.Created]. */
internal fun inviteErrorText(result: CreateInvitationResult): StringResource? = when (result) {
    is CreateInvitationResult.Created -> null
    CreateInvitationResult.Forbidden -> Res.string.users_error_forbidden
    CreateInvitationResult.ServerUnavailable -> Res.string.users_error_server_unavailable
    CreateInvitationResult.ServerUnreachable -> Res.string.users_error_server_unreachable
    CreateInvitationResult.UnexpectedError -> Res.string.users_error_unexpected
}

/** Local time `HH:mm` of [instant] in [timeZone]; an invitation is valid for at most 12 hours. */
internal fun expiryTime(instant: Instant, timeZone: TimeZone = TimeZone.currentSystemDefault()): String {
    val time = instant.toLocalDateTime(timeZone)
    return "${time.hour.toString().padStart(2, '0')}:${time.minute.toString().padStart(2, '0')}"
}
