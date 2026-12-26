import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.w3c.dom.Element

/**
 * Every module with Compose resources has English texts in `values/strings.xml` and the same keys (with the same
 * format arguments) in `values-sk/strings.xml`. Keys marked `translatable="false"` exist only in `values` – Compose
 * resources fall back to the default file.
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
            val problems = translationProblems(english, slovak)
            assertEquals(emptyList(), problems, "$directory: values-sk does not match values")
        }
    }

    @Test
    fun translationRulesAreChecked() {
        val english = mapOf(
            "title" to StringEntry(emptySet(), translatable = false),
            "greeting" to StringEntry(setOf("%1\$s"), translatable = true),
        )
        assertEquals(emptyList(), translationProblems(english, mapOf("greeting" to english.getValue("greeting"))))
        assertEquals(
            listOf("'title' is not translatable but is in values-sk"),
            translationProblems(english, english),
        )
        assertEquals(listOf("'greeting' is missing in values-sk"), translationProblems(english, emptyMap()))
        assertEquals(
            listOf("'greeting': format arguments differ"),
            translationProblems(english, mapOf("greeting" to StringEntry(emptySet(), translatable = true))),
        )
        assertEquals(
            listOf("'extra' is in values-sk but not in values"),
            translationProblems(
                english,
                mapOf("greeting" to english.getValue("greeting"), "extra" to StringEntry(emptySet(), true)),
            ),
        )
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

    /** Format arguments used in the texts of a key and whether the key is translated. */
    private data class StringEntry(val arguments: Set<String>, val translatable: Boolean)

    /** Translatable keys must be in both files with the same arguments; non-translatable ones only in `values`. */
    private fun translationProblems(english: Map<String, StringEntry>, slovak: Map<String, StringEntry>): List<String> =
        english.flatMap { (key, entry) ->
            val translation = slovak[key]
            when {
                !entry.translatable && translation != null -> listOf("'$key' is not translatable but is in values-sk")
                !entry.translatable -> emptyList()
                translation == null -> listOf("'$key' is missing in values-sk")
                translation.arguments != entry.arguments -> listOf("'$key': format arguments differ")
                else -> emptyList()
            }
        } + (slovak.keys - english.keys).map { "'$it' is in values-sk but not in values" }

    /** Key (`string` / `plurals` / `string-array` name) → its format arguments and `translatable` flag. */
    private fun readStrings(file: File): Map<String, StringEntry> {
        assertTrue(file.isFile, "$file is missing")
        val root = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).documentElement
        return (0 until root.childNodes.length)
            .map { root.childNodes.item(it) }
            .filterIsInstance<Element>()
            .associate { element ->
                element.getAttribute("name") to StringEntry(
                    arguments = formatArguments(element.textContent),
                    translatable = element.getAttribute("translatable") != "false",
                )
            }
    }

    private fun formatArguments(text: String): Set<String> =
        Regex("%(\\d+\\$)?[a-z]").findAll(text.replace("%%", "")).map { it.value }.toSet()
}
