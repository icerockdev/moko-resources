package dev.icerock.gradle.generator

import dev.icerock.gradle.generator.resources.plural.JvmPluralResourceGenerator
import dev.icerock.gradle.generator.resources.plural.PluralResourceGenerator
import dev.icerock.gradle.generator.resources.string.JvmStringResourceGenerator
import dev.icerock.gradle.generator.resources.string.StringResourceGenerator
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import java.util.PropertyResourceBundle
import kotlin.test.Test
import kotlin.test.assertEquals

class JvmLocalizationTest {
    @get:Rule
    val folder: TemporaryFolder = TemporaryFolder()

    @Test
    fun stringPreservesLeadingSpaces() {
        val xml = folder.newFolder("base").resolve("strings.xml")
        xml.writeText("""<resources><string name="suffix">  items</string></resources>""")
        val data = StringResourceGenerator(strictLineBreaks = true).generateMetadata(setOf(xml))
        JvmStringResourceGenerator("test", folder.root).generateResourceFiles(data)

        assertEquals("  items", readValue("mokoBundle", "suffix"))
    }

    @Test
    fun pluralPreservesLeadingSpaces() {
        val xml = folder.newFolder("base").resolve("plurals.xml")
        xml.writeText(
            """<resources><plurals name="items"><item quantity="other"> %d items</item></plurals></resources>"""
        )
        val data = PluralResourceGenerator(strictLineBreaks = true).generateMetadata(setOf(xml))
        JvmPluralResourceGenerator("test", folder.root).generateResourceFiles(data)

        assertEquals(" %d items", readValue("mokoPluralsBundle", "items.other"))
    }

    private fun readValue(bundle: String, key: String): String {
        val file = folder.root.resolve("localization/test_$bundle.properties")
        return file.reader().use { PropertyResourceBundle(it).getString(key) }
    }
}
