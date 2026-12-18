package io.github.vladimirizdinsky.nodestead.feature.onboarding.domain

/** The invitation link of an opened deep link, or `null` if it is not a usable invite deep link. */
fun interface ParseInviteDeepLinkUseCase {
    operator fun invoke(uri: String): String?
}

/** [ParseInviteDeepLinkUseCase] over [parseInviteDeepLink]. */
class ParseInviteDeepLinkUseCaseImpl : ParseInviteDeepLinkUseCase {
    override fun invoke(uri: String): String? = parseInviteDeepLink(uri)
}
