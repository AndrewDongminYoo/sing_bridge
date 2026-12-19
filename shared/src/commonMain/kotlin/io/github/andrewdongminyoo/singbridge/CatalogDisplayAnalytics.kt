package io.github.andrewdongminyoo.singbridge

private const val DISPLAY_EVENT_NAME = "catalog_lyric_displayed"
private const val MAX_DEDUPE_IDS = 1024
private val UUID_PATTERN = Regex("^[0-9a-f]{8}-[0-9a-f]{4}-[1-8][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$")
private val SONG_ID_PATTERN = Regex("^[a-z0-9-]+$")
private val ALLOWED_DISPLAY_MODES = setOf("original-only", "original-with-hangul")
private val ALLOWED_PLATFORMS = setOf("android", "ios")
private val OUTGOING_PROPERTIES =
    setOf("display_id", "display_mode", "platform", "song_id", "\$process_person_profile")

data class CatalogDisplayEvent(
    val name: String,
    val displayId: String,
    val songId: String,
    val displayMode: String,
    val platform: String,
) {
    fun properties(): Map<String, String> = mapOf(
        "display_id" to displayId,
        "display_mode" to displayMode,
        "platform" to platform,
        "song_id" to songId,
    )
}

/**
 * Filters an event right before the PostHog SDK queues it, after the SDK added its own context.
 *
 * Returns null for any event other than the display event, which the caller must drop.
 * `$geoip_disable` stops the server from deriving a location from the IP address, and
 * `$process_person_profile` keeps the event anonymous when the SDK sets it.
 */
fun outgoingDisplayProperties(eventName: String, properties: Map<String, Any?>): Map<String, Any?>? {
    if (eventName != DISPLAY_EVENT_NAME) return null
    return properties.filterKeys { it in OUTGOING_PROPERTIES } + ("\$geoip_disable" to true)
}

/**
 * Parses a pipe-delimited WebView analytics message:
 * `catalog_lyric_displayed|<display_id>|<song_id>|<display_mode>`
 *
 * Rejects any payload with extra segments, disallowed values, or unexpected characters so
 * untrusted text (including lyric lines) cannot pass through the native analytics boundary.
 */
fun parseCatalogDisplayEvent(message: String, platform: String): CatalogDisplayEvent? {
    if (platform !in ALLOWED_PLATFORMS) return null
    val parts = message.split('|')
    if (parts.size != 4) return null
    val (eventName, displayId, songId, displayMode) = parts
    if (eventName != DISPLAY_EVENT_NAME) return null
    if (!UUID_PATTERN.matches(displayId)) return null
    if (!SONG_ID_PATTERN.matches(songId) || songId.length > 128) return null
    if (displayMode !in ALLOWED_DISPLAY_MODES) return null
    return CatalogDisplayEvent(
        name = DISPLAY_EVENT_NAME,
        displayId = displayId,
        songId = songId,
        displayMode = displayMode,
        platform = platform,
    )
}

class CatalogDisplayReporter(private val platform: String, private val send: (CatalogDisplayEvent) -> Unit) {
    private val reportedIds = LinkedHashSet<String>()

    fun receive(message: String): Boolean {
        val event = parseCatalogDisplayEvent(message, platform) ?: return false
        if (event.displayId in reportedIds) return false
        if (reportedIds.size >= MAX_DEDUPE_IDS) {
            reportedIds.iterator().let { iterator ->
                if (iterator.hasNext()) {
                    iterator.next()
                    iterator.remove()
                }
            }
        }
        reportedIds.add(event.displayId)
        return runCatching {
            send(event)
            true
        }.getOrElse { false }
    }
}
