package io.github.vladimirizdinsky.nodestead.feature.onboarding.domain

/** URL scheme of the app, registered by the platform entry points (Android intent filter, iOS URL type). */
const val DEEP_LINK_SCHEME = "nodestead"

private val INVITE_DEEP_LINK = Regex("""^$DEEP_LINK_SCHEME://invite/?\?([^#]*)(#.*)?$""", RegexOption.IGNORE_CASE)
private const val LINK_PARAMETER = "link"
private const val HEX_RADIX = 16
private const val ESCAPE_LENGTH = 3 // %XX

/**
 * The invitation link of a deep link `nodestead://invite?link=<url-encoded invitation link>` (the "Open in
 * Nodestead" button of the server's invite page), or `null` when [uri] is not such a deep link or its link is not
 * a usable invitation link ([parseInvitationLink]). Only valid links are returned, so a crafted deep link never gets
 * as far as asking to replace the session.
 */
fun parseInviteDeepLink(uri: String): String? = INVITE_DEEP_LINK.matchEntire(uri.trim())
    ?.groupValues
    ?.get(1)
    ?.split('&')
    ?.firstOrNull { it.startsWith("$LINK_PARAMETER=") }
    ?.substringAfter('=')
    ?.let(::decodeQueryComponent)
    ?.takeIf { parseInvitationLink(it) is ParsedInvitationLink.Valid }

/** Decodes `%XX` (UTF-8) and `+` (space) of a query component; `null` for a broken escape or invalid UTF-8. */
private fun decodeQueryComponent(text: String): String? {
    val bytes = ArrayList<Byte>(text.length)
    var index = 0
    while (index < text.length) {
        when (val char = text[index]) {
            '%' -> {
                val byte = text.substring(index + 1, minOf(index + ESCAPE_LENGTH, text.length))
                    .takeIf { it.length == ESCAPE_LENGTH - 1 && it.all(::isHexDigit) }
                    ?.toIntOrNull(HEX_RADIX)
                    ?: return null
                bytes += byte.toByte()
                index += ESCAPE_LENGTH
            }
            '+' -> {
                bytes += ' '.code.toByte()
                index++
            }
            else -> {
                char.toString().encodeToByteArray().forEach { bytes += it }
                index++
            }
        }
    }
    return runCatching { bytes.toByteArray().decodeToString(throwOnInvalidSequence = true) }.getOrNull()
}

private fun isHexDigit(char: Char): Boolean = char in '0'..'9' || char.lowercaseChar() in 'a'..'f'
