/**
 * App version in `MAJOR.MINOR.PATCH` form (kept in `version.txt` by release-please).
 * `versionCode = MAJOR * 10000 + MINOR * 100 + PATCH`, so MINOR and PATCH must stay below 100.
 */
data class AppVersion(val major: Int, val minor: Int, val patch: Int) {
    init {
        require(major >= 0 && minor >= 0 && patch >= 0) { "Version parts must not be negative: $this" }
        require(minor < PART_LIMIT && patch < PART_LIMIT) { "MINOR and PATCH must be below $PART_LIMIT: $this" }
    }

    val name: String get() = "$major.$minor.$patch"

    val code: Int get() = major * MAJOR_FACTOR + minor * PART_LIMIT + patch

    override fun toString(): String = name

    companion object {
        private const val PART_LIMIT = 100
        private const val MAJOR_FACTOR = 10_000
        private val PATTERN = Regex("""(\d+)\.(\d+)\.(\d+)""")

        fun parse(text: String): AppVersion {
            val match = PATTERN.matchEntire(text.trim())
                ?: throw IllegalArgumentException("Invalid app version '$text', expected MAJOR.MINOR.PATCH")
            val (major, minor, patch) = match.destructured
            return AppVersion(major.toInt(), minor.toInt(), patch.toInt())
        }
    }
}
