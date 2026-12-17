package io.github.vladimirizdinsky.nodestead.feature.onboarding.domain

/** A parsed invitation link: the server address (`scheme://host[:port]`) and the invitation code. */
data class InvitationLink(val serverUrl: String, val code: String)

/** Result of [parseInvitationLink]. */
sealed interface ParsedInvitationLink {
    data class Valid(val link: InvitationLink) : ParsedInvitationLink

    data class Invalid(val error: InvitationLinkError) : ParsedInvitationLink
}

/** Why a pasted text is not a usable invitation link. */
enum class InvitationLinkError {
    /** Not a link of the form `http(s)://<host>[:port]/invite/<code>`. */
    Malformed,

    /** Plain `http` to a public address; only private / local addresses may be used without `https`. */
    InsecureHttp,
}

private val LINK = Regex("""^(https?)://([^/?#@\s]+)/invite/([A-Za-z0-9._~-]+)/?$""", RegexOption.IGNORE_CASE)

/** `[ipv6]` (with at least one `:`) or a host without `:`, then an optional `:port`. */
private val AUTHORITY = Regex("""^(?:\[([0-9a-f.]*:[0-9a-f:.]*)]|([^:\[\]]+))(?::(\d*))?$""")
private val IPV4 = Regex("""^(\d{1,3})\.(\d{1,3})\.(\d{1,3})\.(\d{1,3})$""")
private val IPV4_LIKE = Regex("""^[\d.]+$""")
private val HOST_NAME = Regex("""^[a-z0-9]([a-z0-9-]*[a-z0-9])?(\.[a-z0-9]([a-z0-9-]*[a-z0-9])?)*$""")
private const val MAX_PORT = 65535
private const val MAX_OCTET = 255
private const val IPV6_GROUP_LENGTH = 4

/**
 * Parses an invitation link `http(s)://<host>[:port]/invite/<code>` (surrounding whitespace is ignored).
 * Plain `http` is accepted only for private / local hosts (`10/8`, `172.16/12`, `192.168/16`, `127/8`, `localhost`,
 * `fd00::/8`); any other host must use `https`.
 */
fun parseInvitationLink(text: String): ParsedInvitationLink {
    val match = LINK.matchEntire(text.trim()) ?: return ParsedInvitationLink.Invalid(InvitationLinkError.Malformed)
    val (scheme, authorityText, code) = match.destructured
    val authority = parseAuthority(authorityText.lowercase())
    val secure = scheme.equals("https", ignoreCase = true)
    return when {
        authority == null || !authority.isValid() -> ParsedInvitationLink.Invalid(InvitationLinkError.Malformed)
        !secure && !authority.isPrivate() -> ParsedInvitationLink.Invalid(InvitationLinkError.InsecureHttp)
        else -> ParsedInvitationLink.Valid(InvitationLink(authority.serverUrl(secure), code))
    }
}

/** Host (IPv6 without brackets) and optional port of a link. */
private data class Authority(val host: String, val port: String?) {
    private val isIpv6 get() = ':' in host

    fun isValid(): Boolean {
        val validHost = isIpv6 || ipv4Octets(host) != null || (!IPV4_LIKE.matches(host) && HOST_NAME.matches(host))
        return validHost && (port == null || port.toIntOrNull() in 1..MAX_PORT)
    }

    @Suppress("MagicNumber") // the private address ranges
    fun isPrivate(): Boolean {
        val octets = ipv4Octets(host)
        return when {
            host == "localhost" -> true
            isIpv6 -> host.substringBefore(':').padStart(IPV6_GROUP_LENGTH, '0').startsWith("fd")
            octets == null -> false
            else -> octets[0] == 10 || octets[0] == 127 || (octets[0] == 172 && octets[1] in 16..31) ||
                (octets[0] == 192 && octets[1] == 168)
        }
    }

    fun serverUrl(secure: Boolean): String = buildString {
        append(if (secure) "https" else "http").append("://")
        append(if (isIpv6) "[$host]" else host)
        port?.let { append(':').append(it) }
    }
}

private fun parseAuthority(text: String): Authority? = AUTHORITY.matchEntire(text)?.let { match ->
    Authority(host = match.groups[1]?.value ?: match.groupValues[2], port = match.groups[3]?.value)
}

private fun ipv4Octets(host: String): List<Int>? = IPV4.matchEntire(host)
    ?.groupValues
    ?.drop(1)
    ?.map { it.toInt() }
    ?.takeIf { octets -> octets.all { it <= MAX_OCTET } }
