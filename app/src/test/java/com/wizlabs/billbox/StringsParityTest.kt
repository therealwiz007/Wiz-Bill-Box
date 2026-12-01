package com.wizlabs.billbox

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Every shipped locale's strings must be well-formed, name an English key and keep its %1$d / %1$s placeholders (PLAN §5.5). */
class StringsParityTest {
    private val res = File("src/main/res")
    private val rx = Regex("""<string name="([a-z_0-9]+)"[^>]*>(.*?)</string>""", RegexOption.DOT_MATCHES_ALL)
    private fun read(dir: String) = res.resolve(dir).listFiles { f -> f.name.startsWith("strings") && f.name.endsWith(".xml") }.orEmpty()
        .flatMap { f -> rx.findAll(f.readText()).map { it.groupValues[1] to it.groupValues[2] }.toList() }.toMap()
    private val en = read("values")
    private val locales = listOf("values-hi", "values-es", "values-pt-rBR", "values-in", "values-ar", "values-ru", "values-tr", "values-vi", "values-fr", "values-de", "values-bn")

    @Test fun twelveLocalesExist() {
        assertEquals(11, locales.count { res.resolve(it).isDirectory })
        assertTrue(en.size > 240)
    }

    @Test fun everyTranslatedKeyExistsInEnglishWithSamePlaceholders() {
        for (l in locales) {
            for ((k, v) in read(l)) {
                assertTrue("$l: unknown key $k", k in en)
                val want = Regex("""%\d\$[ds]""").findAll(en.getValue(k)).map { it.value }.toSet()
                val got = Regex("""%\d\$[ds]""").findAll(v).map { it.value }.toSet()
                assertEquals("$l: $k placeholders", want, got)
            }
        }
    }

    @Test fun newLocalesCoverAllTheItemDetailStrings() {
        val v21 = res.resolve("values/strings_v21.xml").readText().let { t -> rx.findAll(t).map { it.groupValues[1] }.toSet() }
        for (l in locales) {
            val have = read(l).keys
            assertTrue("$l is missing ${v21 - have}", have.containsAll(v21))
        }
    }

    @Test fun noUnescapedApostrophes() {
        for (l in locales) for ((k, v) in read(l)) v.forEachIndexed { i, ch ->
            assertTrue("$l: $k has an unescaped apostrophe", ch != 39.toChar() || (i > 0 && v[i - 1] == 92.toChar()))
        }
    }
}
