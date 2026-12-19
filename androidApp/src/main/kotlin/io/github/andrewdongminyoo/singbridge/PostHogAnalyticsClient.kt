package io.github.andrewdongminyoo.singbridge

import android.content.Context
import com.posthog.PostHog
import com.posthog.android.PostHogAndroid
import com.posthog.android.PostHogAndroidConfig

internal object PostHogAnalyticsClient {
    private var configuredToken: String? = null

    @Synchronized
    fun configureIfNeeded(context: Context, projectToken: String, host: String) {
        val normalizedToken = projectToken.trim()
        if (normalizedToken.isEmpty() || configuredToken == normalizedToken) return
        val normalizedHost = host.trim().ifEmpty { "https://us.i.posthog.com" }
        val config = PostHogAndroidConfig(
            projectToken = normalizedToken,
            host = normalizedHost,
            captureApplicationLifecycleEvents = false,
            captureDeepLinks = false,
            captureScreenViews = false,
            capturePushNotificationSubscriptions = false,
            capturePushNotificationOpened = false,
        ).apply {
            sessionReplay = false
            preloadFeatureFlags = false
            sendFeatureFlagEvent = false
            addBeforeSend { event ->
                outgoingDisplayProperties(event.event, event.properties.orEmpty())?.let { approved ->
                    val properties = mutableMapOf<String, Any>()
                    approved.forEach { (key, value) -> if (value != null) properties[key] = value }
                    event.copy(properties = properties).also { it.options = event.options }
                }
            }
        }
        PostHogAndroid.setup(context.applicationContext, config)
        configuredToken = normalizedToken
    }

    fun capture(event: CatalogDisplayEvent) {
        PostHog.capture(event = event.name, properties = event.properties())
    }
}
