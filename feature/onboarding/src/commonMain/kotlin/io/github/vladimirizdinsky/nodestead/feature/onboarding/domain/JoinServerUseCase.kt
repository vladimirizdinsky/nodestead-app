package io.github.vladimirizdinsky.nodestead.feature.onboarding.domain

/** Maximum length of a name (after trimming), as accepted by the server. */
const val MAX_NAME_LENGTH = 40

/** Joins the server of the pasted invitation [link] as [name]; on success the app has a session. */
fun interface JoinServerUseCase {
    suspend operator fun invoke(link: String, name: String): JoinResult
}

/** [JoinServerUseCase] that parses the link, then redeems it through the [repository] with the trimmed name. */
class JoinServerUseCaseImpl(private val repository: InvitationRepository) : JoinServerUseCase {
    override suspend fun invoke(link: String, name: String): JoinResult {
        val trimmed = name.trim()
        return when (val parsed = parseInvitationLink(link)) {
            is ParsedInvitationLink.Invalid -> JoinResult.InvalidLink(parsed.error)
            is ParsedInvitationLink.Valid -> if (trimmed.length in 1..MAX_NAME_LENGTH) {
                repository.redeem(parsed.link, trimmed)
            } else {
                JoinResult.InvalidName
            }
        }
    }
}
