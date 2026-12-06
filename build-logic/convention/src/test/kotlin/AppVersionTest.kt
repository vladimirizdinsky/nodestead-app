import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class AppVersionTest {
    @Test
    fun versionCodeFollowsTheFormula() {
        assertEquals(100, AppVersion.parse("0.1.0").code)
        assertEquals(203, AppVersion.parse("0.2.3").code)
        assertEquals(10402, AppVersion.parse("1.4.2").code)
        assertEquals(129_999, AppVersion.parse("12.99.99").code)
    }

    @Test
    fun versionCodeGrowsWithEveryRelease() {
        val versions = listOf("0.1.0", "0.1.1", "0.2.0", "0.10.0", "1.0.0", "1.0.1", "2.0.0").map(AppVersion::parse)
        assertEquals(versions.sortedBy { it.code }, versions)
    }

    @Test
    fun parsesVersionFileWithNewline() {
        assertEquals("0.1.0", AppVersion.parse("0.1.0\n").name)
    }

    @Test
    fun rejectsInvalidVersions() {
        listOf("", "1.0", "1.0.0-beta", "v1.0.0", "1.100.0", "1.0.100").forEach {
            assertFailsWith<IllegalArgumentException>("'$it' must be rejected") { AppVersion.parse(it) }
        }
    }

    @Test
    fun signingNeedsAllVariables() {
        val all = mapOf(
            "SIGNING_STORE_FILE" to "/tmp/release.jks",
            "SIGNING_STORE_PASSWORD" to "store-pass",
            "SIGNING_KEY_ALIAS" to "alias",
            "SIGNING_KEY_PASSWORD" to "key-pass",
        )
        assertEquals("alias", SigningEnv.read(all::get)?.keyAlias)
        assertNull(SigningEnv.read((all - "SIGNING_KEY_PASSWORD")::get))
        assertNull(SigningEnv.read((all + ("SIGNING_KEY_ALIAS" to " "))::get))
    }
}
