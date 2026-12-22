package io.github.vladimirizdinsky.nodestead.core.localnetwork

/** `scheme://`, then `[ipv6]` or a host without `:`, an optional `:port` and an optional trailing `/`. */
private val SERVER_URL = Regex(
    """^[a-z][a-z0-9+.-]*://(?:\[([^\]/]+)]|([^:/\[\]]+))(?::\d+)?/?$""",
    RegexOption.IGNORE_CASE,
)
private val IPV4 = Regex("""^(\d{1,3})\.(\d{1,3})\.(\d{1,3})\.(\d{1,3})$""")
private val IPV4_LIKE = Regex("""^[\d.]+$""")
private const val MAX_OCTET = 255
private const val IPV6_GROUP_LENGTH = 4
private const val IPV6_GROUP_COUNT = 8
private const val IPV6_RADIX = 16
private val IPV6_LOOPBACK = listOf(0, 0, 0, 0, 0, 0, 0, 1)
private val LOCAL_DOMAINS = listOf(".local", ".home.arpa", ".lan")

/**
 * Whether the host of a normalized server address `scheme://host[:port]` (IPv6 in brackets) is local, see
 * [isLocalHost]. Anything that is not such an address is not local.
 */
fun isLocalServerUrl(serverUrl: String): Boolean = SERVER_URL.matchEntire(serverUrl.trim())
    ?.let { match -> isLocalHost(match.groups[1]?.value ?: match.groupValues[2]) }
    ?: false

/**
 * Whether a host (IPv6 with or without brackets) is in the home network: IPv4 `10/8`, `172.16/12`, `192.168/16`,
 * `127/8`; IPv6 `::1`, `fd00::/8`, `fe80::/10`; single-label host names (e.g. `localhost`, `raspberrypi`) and names
 * under `.local`, `.home.arpa` or `.lan`. An empty host is not local.
 */
fun isLocalHost(host: String): Boolean {
    val name = host.lowercase().removeSurrounding("[", "]")
    val octets = ipv4Octets(name)
    return when {
        name.isBlank() -> false
        ':' in name -> ipv6Groups(name)?.let(::isPrivateIpv6) ?: false
        octets != null -> isPrivateIpv4(octets)
        IPV4_LIKE.matches(name) -> false
        else -> isLocalHostName(name)
    }
}

private fun ipv4Octets(host: String): List<Int>? = IPV4.matchEntire(host)
    ?.groupValues
    ?.drop(1)
    ?.map { it.toInt() }
    ?.takeIf { octets -> octets.all { it <= MAX_OCTET } }

/** `10/8`, `127/8`, `172.16/12`, `192.168/16`. */
@Suppress("MagicNumber") // the private address ranges
private fun isPrivateIpv4(octets: List<Int>): Boolean = octets[0] == 10 || octets[0] == 127 ||
    (octets[0] == 172 && octets[1] in 16..31) || (octets[0] == 192 && octets[1] == 168)

/** Loopback `::1`, unique local `fd00::/8` and link-local `fe80::/10`. */
@Suppress("MagicNumber") // the private address ranges
private fun isPrivateIpv6(groups: List<Int>): Boolean = groups == IPV6_LOOPBACK ||
    (groups[0] and 0xff00) == 0xfd00 || (groups[0] and 0xffc0) == 0xfe80

/** Single-label names (e.g. `localhost`, `raspberrypi`) and names under `.local`, `.home.arpa` or `.lan`. */
private fun isLocalHostName(host: String): Boolean = '.' !in host || LOCAL_DOMAINS.any { host.endsWith(it) }

/** The eight 16-bit groups of an IPv6 address (`::` expanded), or `null` if it is not a plain IPv6 address. */
private fun ipv6Groups(host: String): List<Int>? {
    val halves = host.split("::")
    val compressed = halves.size == 2
    val head = halves[0].ipv6Parts()
    val tail = halves.getOrNull(1)?.ipv6Parts().orEmpty()
    val missing = IPV6_GROUP_COUNT - head.size - tail.size
    val fits = if (compressed) missing >= 1 else halves.size == 1 && missing == 0
    val groups = (head + List(if (compressed) missing.coerceAtLeast(0) else 0) { "0" } + tail)
        .map { group -> group.takeIf { it.length <= IPV6_GROUP_LENGTH }?.toIntOrNull(IPV6_RADIX) }
    return groups.takeIf { fits && null !in groups }?.filterNotNull()
}

private fun String.ipv6Parts(): List<String> = if (isEmpty()) emptyList() else split(':')
