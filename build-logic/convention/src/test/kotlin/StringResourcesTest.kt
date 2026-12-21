import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.w3c.dom.Element

/**
 * Every module with Compose resources has English texts in `values/strings.xml` and the same keys (with the same
 * format arguments) in `values-sk/strings.xml`.
 */
class StringResourcesTest {
    private val repositoryRoot = File(System.getProperty("nodestead.repositoryRoot"))

    private val resourceDirectories: List<File> = repositoryRoot.walkTopDown()
        .onEnter { it.name != "build" && it.name != "build-logic" && !it.name.startsWith(".") }
        .filter { it.isDirectory && it.name == "composeResources" }
        .toList()

    @Test
    fun modulesWithUiHaveStringResources() {
        val modules = resourceDirectories.map { it.relativeTo(repositoryRoot).invariantSeparatorsPath }
        listOf("composeApp", "feature/maintenance", "feature/onboarding").forEach { module ->
            assertTrue(modules.any { it.startsWith("$module/") }, "$module has no composeResources: $modules")
        }
    }

    @Test
    fun englishAndSlovakHaveTheSameKeys() {
        resourceDirectories.forEach { directory ->
            val english = readStrings(File(directory, "values/strings.xml"))
            val slovak = readStrings(File(directory, "values-sk/strings.xml"))
            assertTrue(english.isNotEmpty(), "$directory: values/strings.xml is empty")
            assertEquals(english.keys, slovak.keys, "$directory: keys in values and values-sk differ")
            english.forEach { (key, arguments) ->
                assertEquals(arguments, slovak[key], "$directory: format arguments of '$key' differ")
            }
        }
    }

    @Test
    fun textsNeverMentionInvitations() {
        resourceDirectories.forEach { directory ->
            listOf("values", "values-sk").forEach { values ->
                readTexts(File(directory, "$values/strings.xml")).forEach { (key, text) ->
                    assertTrue(
                        !mentionsInvitation(text),
                        "$directory/$values: '$key' mentions an invitation: $text",
                    )
                }
            }
        }
    }

    @Test
    fun invitationWordsAreFound() {
        assertTrue(mentionsInvitation("Use invitation"))
        assertTrue(mentionsInvitation("Použiť pozvánku"))
        assertTrue(!mentionsInvitation("Not a connection link (https://<server>/invite/<code>)."))
    }

    @Test
    fun formatArgumentsAreFound() {
        assertEquals(setOf("%1\$s", "%2\$d"), formatArguments("From %1\$s, %2\$d left, 100%%"))
    }

    /** Key → full text of the element (all items of `plurals` / `string-array`). */
    private fun readTexts(file: File): Map<String, String> {
        assertTrue(file.isFile, "$file is missing")
        val root = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).documentElement
        return (0 until root.childNodes.length)
            .map { root.childNodes.item(it) }
            .filterIsInstance<Element>()
            .associate { element -> element.getAttribute("name") to element.textContent }
    }

    /** The `/invite/` URL path is a technical detail shown in the link format, not wording for the user. */
    private fun mentionsInvitation(text: String): Boolean =
        Regex("invit|pozv", RegexOption.IGNORE_CASE).containsMatchIn(text.replace("/invite/", "/"))

    /** Key (`string` / `plurals` / `string-array` name) → format arguments used in its texts. */
    private fun readStrings(file: File): Map<String, Set<String>> {
        assertTrue(file.isFile, "$file is missing")
        val root = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).documentElement
        return (0 until root.childNodes.length)
            .map { root.childNodes.item(it) }
            .filterIsInstance<Element>()
            .associate { element -> element.getAttribute("name") to formatArguments(element.textContent) }
    }

    private fun formatArguments(text: String): Set<String> =
        Regex("%(\\d+\\$)?[a-z]").findAll(text.replace("%%", "")).map { it.value }.toSet()
}
