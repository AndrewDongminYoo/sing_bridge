package io.github.andrewdongminyoo.singbridge

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class YouTubeEmbedTest {
    @Test
    fun catalogDataCannotTerminateItsScriptElement() {
        val html = youtubeCatalogHtml("""[{"time":0,"text":"</script><script>throw 1</script><!--<script>\"\\"}]""")
        assertEquals(1, Regex("<script>").findAll(html).count())
        assertEquals(1, Regex("</script>").findAll(html).count())
        assertTrue(html.contains("\\u003c/script>"))
        assertFalse(html.contains("<!--"))
    }

    @Test
    fun templateMarkersInCatalogDataAreNotReplacedAgain() {
        val catalog = youtubeCatalogHtml("""[{"time":0,"text":"__LYRICS__ __CATALOG__ __APP_ORIGIN__"}]""")
        val html = buildYoutubeEmbedHtml("io.github.andrewdongminyoo.singbridge", catalog)
        assertTrue(html.contains("\"text\":\"__LYRICS__ __CATALOG__ __APP_ORIGIN__\""))
    }

    @Test
    fun usesInstalledAppIdentityAndRejectsHtmlInjection() {
        val html = youtubeEmbedHtml("io.github.andrewdongminyoo.singbridge")
        assertTrue(html.contains("origin: 'https://io.github.andrewdongminyoo.singbridge'"))
        assertFalse(html.contains("__APP_ORIGIN__"))
        assertFailsWith<IllegalArgumentException> { youtubeEmbedHtml("app';alert(1)//") }
        assertFailsWith<IllegalArgumentException> { youtubeEmbedHtml("") }
    }

    @Test
    fun assemblesCatalogWithOnlyRetiredStorageCleanupAndShareNotice() {
        val html = youtubeEmbedHtml("io.github.andrewdongminyoo.singbridge")
        assertTrue(html.contains("id=\"catalog-list\""))
        assertTrue(html.contains("id=\"credits-screen\""))
        assertTrue(html.contains("const catalogLyricSource"))
        assertFalse(html.contains("__CATALOG__"))
        assertFalse(html.contains("__LYRICS__"))
        assertFalse(html.contains("lrclib.net"))
        assertFalse(html.contains("googleapis.com"))
        assertTrue(html.contains("localStorage.removeItem('singbridge.practice.v1')"))
        assertTrue(html.contains("localStorage.removeItem('singbridge.pronunciation-target.v1')"))
        assertFalse(html.contains("localStorage.getItem"))
        assertFalse(html.contains("localStorage.setItem"))
        assertFalse(html.contains("localStorage.clear"))
        assertTrue(html.contains("id=\"old-share-form\""))
        assertFalse(html.contains("singBridgeConfigurePronunciation"))
        assertFalse(html.contains("share-practice"))
    }
}
