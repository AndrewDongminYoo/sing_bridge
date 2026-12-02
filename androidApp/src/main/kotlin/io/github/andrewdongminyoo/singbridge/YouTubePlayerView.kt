package io.github.andrewdongminyoo.singbridge

import android.annotation.SuppressLint
import android.content.Intent
import android.view.View
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.ComponentActivity

@SuppressLint("SetJavaScriptEnabled", "ViewConstructor")
internal class YouTubePlayerView(private val activity: ComponentActivity) : FrameLayout(activity) {
    private val webView: WebView
    private var active = false
    private val packageName = activity.packageName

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
                    if (url != "https://$packageName/") return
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
            loadDataWithBaseURL("https://$packageName/", youtubeEmbedHtml(packageName), "text/html", "utf-8", null)
        }
        addView(webView, LayoutParams(-1, -1))
    }

    fun setActive(value: Boolean) {
        active = value
        updatePlayback(webView)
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
        webView.stopLoading()
        webView.loadUrl("about:blank")
        webView.removeAllViews()
        webView.destroy()
    }
}
