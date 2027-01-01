package com.maxrave.simpmusic.shiroikuma

import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The search of the UI page: its index against the page's source, and what it finds. */
class SkPageSearchTest {
    private val order = SkSection.entries.toList()
    private val index = SkPageIndex()

    private val text = "\"((?:[^\"\\\\]|\\\\.)*)\""
    private val token =
        Regex("\\b(PillRow|SwitchRow|SliderRow|ValueRow|InfoRow|GroupLabel|PreviewFrame|Confirm|showToast|copy)\\b|sk\\(\\s*$text,\\s*$text,?\\s*\\)")

    /** What the page says in its rows, by section, read from its source. */
    private fun written(): Map<SkSection, List<SkText>> {
        val file = "src/commonMain/kotlin/com/maxrave/simpmusic/shiroikuma/OngakuUiScreen.kt"
        val source = Files.readString(listOf(Path.of(file), Path.of("composeApp/$file")).first { Files.isRegularFile(it) })
        val page = source.substringAfter("when (section) {").substringBefore("else -> RoleRows(section")
        val heads = Regex("\\n {32}(SkSection\\.[^{]*?) -> \\{").findAll(page).toList()
        return heads
            .flatMapIndexed { i, head ->
                val block = page.substring(head.range.last, heads.getOrNull(i + 1)?.range?.first ?: page.length)
                var inRow = false
                val found =
                    token.findAll(block).mapNotNull { m ->
                        val call = m.groupValues[1]
                        if (call.isNotEmpty()) {
                            inRow = call.endsWith("Row")
                            null
                        } else if (inRow) {
                            sk(m.groupValues[2].removeSuffix(": "), m.groupValues[3].removeSuffix(": "))
                        } else {
                            null
                        }
                    }.toList()
                Regex("SkSection\\.(\\w+)").findAll(head.groupValues[1]).map { SkSection.valueOf(it.groupValues[1]) to found }.toList()
            }.toMap()
    }

    @Test
    fun everyRowOfThePageIsInTheIndex() {
        val written = written()
        assertTrue(written.values.sumOf { it.size } > 50, "The page's source was not read")
        written.forEach { (section, texts) ->
            val indexed = skSearchRows(section).flatMap { listOf(it.label) + it.words }.toSet()
            assertEquals(emptyList(), texts.filter { it !in indexed }, "Missing in the index of $section")
        }
    }

    @Test
    fun noTwoRowsOfASectionShareALabel() {
        order.forEach { section ->
            val labels = skSearchRows(section).map { it.label }
            assertEquals(emptyList(), labels.groupBy { it.en }.filter { it.value.size > 1 }.keys.toList(), "$section, English")
            assertEquals(emptyList(), labels.groupBy { it.ja }.filter { it.value.size > 1 }.keys.toList(), "$section, Japanese")
        }
    }

    @Test
    fun bothLanguagesFindTheSameRow() {
        listOf("corner roundness", "ROUNDNESS corner", "角の丸み").forEach { query ->
            val hit = index.search(query, order).first()
            assertEquals(SkSection.SHAPE, hit.section, query)
            assertEquals("Corner roundness", hit.label?.en, query)
        }
    }

    @Test
    fun headingsComeFirstAndOptionsLeadToTheirRow() {
        assertEquals(null, index.search("lyrics", order).first().label)
        assertEquals("Weight", index.search("semi bold", order).single().label?.en)
        assertEquals("Language", index.search("francais", order).single().label?.en)
        assertEquals(emptyList(), index.search("qqqq", order))
        assertEquals(emptyList(), index.search("  ", order))
    }

    @Test
    fun foldingKeepsVoicedKanaApart() {
        assertEquals("cafe abc", skFold("Café ＡＢＣ"))
        assertTrue(skFold("か") !in skFold("が"))
    }
}
