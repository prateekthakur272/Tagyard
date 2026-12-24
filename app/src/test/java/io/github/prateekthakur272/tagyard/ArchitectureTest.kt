package io.github.prateekthakur272.tagyard

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Test

/** One module, so the layering is checked here instead of by Gradle. */
class ArchitectureTest {
    private val root = File("src/main/java/io/github/prateekthakur272/tagyard")
    private val base = "import io.github.prateekthakur272.tagyard."

    private fun imports(layer: String, forbidden: List<String>): List<String> {
        val files = File(root, layer).walk().filter { it.extension == "kt" }.toList()
        check(files.isNotEmpty()) { "No sources found for $layer" }
        return files.flatMap { file ->
            file.readLines()
                .filter { line -> forbidden.any { line.startsWith(it) } }
                .map { "${file.name}: $it" }
        }
    }

    @Test fun domainDependsOnNothingAboveItOrOnAndroid() {
        val forbidden = listOf(
            "import android", "import dagger", "import okhttp", "import retrofit",
            "${base}data", "${base}service", "${base}ui", "${base}di", "${base}app",
        )
        assertEquals(emptyList<String>(), imports("domain", forbidden))
    }

    @Test fun dataAndServiceOnlyMeetThroughTheDomain() {
        assertEquals(emptyList<String>(), imports("data", listOf("${base}service", "${base}ui", "${base}app")))
        assertEquals(emptyList<String>(), imports("service", listOf("${base}data", "${base}ui", "${base}app")))
    }

    @Test fun screensKnowNeitherTheAppShellNorTheData() {
        assertEquals(emptyList<String>(), imports("ui", listOf("${base}app", "${base}data")))
    }
}
