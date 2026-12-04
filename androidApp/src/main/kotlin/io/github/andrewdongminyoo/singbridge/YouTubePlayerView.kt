package io.github.andrewdongminyoo.singbridge

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.view.View
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.webkit.WebMessageCompat
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature

@SuppressLint("SetJavaScriptEnabled", "ViewConstructor")
internal class YouTubePlayerView(private val activity: ComponentActivity) : FrameLayout(activity) {
    private val webView: WebView
    private var active = false
    private val packageName = activity.packageName
    private val origin = "https://$packageName"
    private val metaData = activity.packageManager
        .getApplicationInfo(packageName, PackageManager.GET_META_DATA).metaData
    private val publicKey = metaData?.getString("$packageName.REVENUECAT_PUBLIC_KEY").orEmpty()
    private val postHogToken = metaData?.getString("$packageName.POSTHOG_PROJECT_TOKEN").orEmpty()
    private val postHogHost = metaData?.getString("$packageName.POSTHOG_HOST").orEmpty()
    private var confirmation: AlertDialog? = null
    private var subscription: CatalogStoreSubscription? = null
    private var displayReporter: CatalogDisplayReporter? = null

    init {
        webView = WebView(activity).apply {
            // No stretch at the scroll ends (#75).
            overScrollMode = View.OVER_SCROLL_NEVER
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            // Lyric taps start the cross-origin player; the page keeps initial playback disabled.
            settings.mediaPlaybackRequiresUserGesture = false
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, url: String?) {
                    if (url != "$origin/") return
                    updatePlayback(view)
                }

                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    if (!request.isForMainFrame) return false
                    if (request.hasGesture() && request.url.scheme == "https") {
                        runCatching { activity.startActivity(Intent(Intent.ACTION_VIEW, request.url)) }
                    }
                    return true
                }
            }
            if (publicKey.isNotBlank() && WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)) {
                val billing = CatalogStoreSubscription(
                    publicKey,
                    android = true,
                    evaluate = { script -> evaluateJavascript(script, null) },
                    confirm = ::confirmPurchase,
                )
                subscription = billing
                WebViewCompat.addWebMessageListener(this, "singBridgeBilling", setOf(origin)) {
                        _,
                        message,
                        _,
                        mainFrame,
                        _,
                    ->
                    if (mainFrame && message.type == WebMessageCompat.TYPE_STRING) {
                        message.data?.let { billing.receive(it, interactive = active) }
                    }
                }
                if (postHogToken.isNotBlank()) {
                    PostHogAnalyticsClient.configureIfNeeded(activity, postHogToken, postHogHost)
                    val reporter = CatalogDisplayReporter(
                        platform = "android",
                        send = PostHogAnalyticsClient::capture,
                    )
                    displayReporter = reporter
                    WebViewCompat.addWebMessageListener(this, "singBridgeAnalytics", setOf(origin)) {
                            _,
                            message,
                            _,
                            mainFrame,
                            _,
                        ->
                        if (mainFrame && message.type == WebMessageCompat.TYPE_STRING) {
                            message.data?.let(reporter::receive)
                        }
                    }
                }
            }
            val html = youtubeEmbedHtml(packageName, samplePreview = publicKey.isBlank())
            loadDataWithBaseURL("$origin/", html, "text/html", "utf-8", null)
        }
        addView(webView, LayoutParams(-1, -1))
    }

    fun setActive(value: Boolean) {
        if (active == value) return
        active = value
        updatePlayback(webView)
    }

    private fun confirmPurchase(price: String) {
        if (!active || activity.isFinishing || activity.isDestroyed) {
            subscription?.completePurchaseConfirmation(false)
            return
        }
        confirmation = AlertDialog.Builder(activity)
            .setTitle("월간 구독")
            .setMessage("매월 $price · 해지하기 전까지 자동으로 갱신돼요. Google Play에서 구독을 관리할 수 있어요.")
            .setPositiveButton("계속") { _, _ -> subscription?.completePurchaseConfirmation(active) }
            .setNegativeButton("취소") { _, _ -> subscription?.completePurchaseConfirmation(false) }
            .setOnCancelListener { subscription?.completePurchaseConfirmation(false) }
            .show()
    }

    private fun updatePlayback(view: WebView) {
        if (active) {
            view.onResume()
            view.evaluateJavascript("window.singBridgeResume && window.singBridgeResume()", null)
        } else {
            view.evaluateJavascript("window.singBridgePause && window.singBridgePause()", null)
            view.onPause()
        }
    }

    fun release() {
        subscription?.dispose()
        confirmation?.dismiss()
        if (subscription != null) WebViewCompat.removeWebMessageListener(webView, "singBridgeBilling")
        if (displayReporter != null) WebViewCompat.removeWebMessageListener(webView, "singBridgeAnalytics")
        webView.stopLoading()
        webView.loadUrl("about:blank")
        webView.removeAllViews()
        webView.destroy()
    }
}
