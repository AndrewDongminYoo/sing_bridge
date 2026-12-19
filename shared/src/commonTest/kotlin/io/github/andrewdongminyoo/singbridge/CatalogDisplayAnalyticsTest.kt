package io.github.andrewdongminyoo.singbridge

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CatalogDisplayAnalyticsTest {
    private val validUuid = "123e4567-e89b-42d3-a456-426614174000"
    private val secondUuid = "987e6543-e21b-42d3-a456-426614174111"

    @Test
    fun parsesValidDisplayEventAndExposesAllowedPropertiesOnly() {
        val event = parseCatalogDisplayEvent(
            "catalog_lyric_displayed|$validUuid|sample-hangul|original-with-hangul",
            platform = "android",
        )
        assertNotNull(event)
        assertEquals("catalog_lyric_displayed", event.name)
        assertEquals(validUuid, event.displayId)
        assertEquals("sample-hangul", event.songId)
        assertEquals("original-with-hangul", event.displayMode)
        assertEquals("android", event.platform)
        assertEquals(
            mapOf(
                "display_id" to validUuid,
                "display_mode" to "original-with-hangul",
                "platform" to "android",
                "song_id" to "sample-hangul",
            ),
            event.properties(),
        )
    }

    @Test
    fun rejectsInvalidFieldsExtraSegmentsAndUnsupportedPlatforms() {
        val invalidMessages = listOf(
            "",
            "other_event|$validUuid|sample-original|original-only",
            "catalog_lyric_displayed|not-a-uuid|sample-original|original-only",
            "catalog_lyric_displayed|$validUuid|Sample_Upper|original-only",
            "catalog_lyric_displayed|$validUuid|sample-original|hangul-only",
            "catalog_lyric_displayed|$validUuid|sample-original|original-only|extra-lyric-text",
            "catalog_lyric_displayed|$validUuid|${"a".repeat(129)}|original-only",
        )
        for (message in invalidMessages) {
            assertNull(parseCatalogDisplayEvent(message, "ios"), "Expected rejection for: $message")
        }
        assertNull(
            parseCatalogDisplayEvent(
                "catalog_lyric_displayed|$validUuid|sample-original|original-only",
                platform = "web",
            ),
        )
    }

    @Test
    fun outgoingPropertiesDropSdkContextAndDisableLocationLookup() {
        val event = assertNotNull(
            parseCatalogDisplayEvent("catalog_lyric_displayed|$validUuid|sample-original|original-only", "ios"),
        )
        val captured = event.properties() + mapOf(
            "\$device_model" to "iPhone17,1",
            "\$ip" to "192.0.2.1",
            "\$os_version" to "27.2.1",
            "\$process_person_profile" to false,
            "lyric" to "untrusted",
        )

        assertEquals(
            event.properties() + mapOf("\$geoip_disable" to true, "\$process_person_profile" to false),
            outgoingDisplayProperties(event.name, captured),
        )
        assertNull(outgoingDisplayProperties("\$screen", captured))
    }

    @Test
    fun deduplicatesRepeatedDisplayIdsAndAllowsDistinctSessions() {
        val sent = mutableListOf<CatalogDisplayEvent>()
        val reporter = CatalogDisplayReporter(platform = "ios", send = sent::add)

        assertTrue(reporter.receive("catalog_lyric_displayed|$validUuid|sample-original|original-only"))
        assertFalse(reporter.receive("catalog_lyric_displayed|$validUuid|sample-original|original-only"))
        assertTrue(reporter.receive("catalog_lyric_displayed|$secondUuid|sample-original|original-only"))

        assertEquals(2, sent.size)
        assertEquals(listOf(validUuid, secondUuid), sent.map { it.displayId })
    }

    @Test
    fun swallowsSinkFailuresWithoutThrowing() {
        val reporter = CatalogDisplayReporter(platform = "android") {
            error("Simulated analytics outage")
        }

        assertFalse(reporter.receive("catalog_lyric_displayed|$validUuid|sample-original|original-only"))
    }
}
