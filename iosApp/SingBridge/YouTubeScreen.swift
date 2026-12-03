import SwiftUI
import WebKit
import Shared

struct YouTubeScreen: View {
    @Environment(\.scenePhase) private var scenePhase
    var active = true

    var body: some View {
        // The page stays inside the safe area; its paper color fills the strip behind the status bar.
        YouTubeWebView(active: active && scenePhase == .active)
            .background(Color(.sRGB, red: 0xFA / 255.0, green: 0xF7 / 255.0, blue: 0xEF / 255.0).ignoresSafeArea())
    }
}

private struct YouTubeWebView: UIViewRepresentable {
    let active: Bool

    func makeCoordinator() -> Coordinator { Coordinator() }

    func makeUIView(context: Context) -> WKWebView {
        let configuration = WKWebViewConfiguration()
        configuration.allowsInlineMediaPlayback = true
        configuration.mediaTypesRequiringUserActionForPlayback = .all
        configuration.allowsPictureInPictureMediaPlayback = false
        #if DEBUG
        if let song = UserDefaults.standard.volatileDomain(forName: UserDefaults.argumentDomain)["SingBridgeCatalogSong"] as? String,
           ["sample-original", "sample-hangul"].contains(song) {
            let source = """
                if (typeof openCatalogSong === 'function') {
                  const open = () => openCatalogSong('\(song)');
                  const ready = window.onYouTubeIframeAPIReady;
                  if (apiReady) open(); else window.onYouTubeIframeAPIReady = () => { ready(); open(); };
                }
                """
            configuration.userContentController.addUserScript(WKUserScript(source: source, injectionTime: .atDocumentEnd, forMainFrameOnly: true))
        }
        #endif
        let webView = WKWebView(frame: .zero, configuration: configuration)
        webView.navigationDelegate = context.coordinator
        let appId = Bundle.main.bundleIdentifier!
        webView.loadHTMLString(
            YouTubeEmbedKt.youtubeEmbedHtml(appId: appId),
            baseURL: URL(string: "https://\(appId)/")!
        )
        return webView
    }

    func updateUIView(_ webView: WKWebView, context: Context) {
        context.coordinator.active = active
        context.coordinator.updatePlayback(webView)
    }

    static func dismantleUIView(_ webView: WKWebView, coordinator: Coordinator) {
        webView.pauseAllMediaPlayback()
        webView.setAllMediaPlaybackSuspended(true)
        webView.stopLoading()
        webView.navigationDelegate = nil
        webView.loadHTMLString("", baseURL: nil)
    }

    final class Coordinator: NSObject, WKNavigationDelegate {
        var active = false

        func updatePlayback(_ webView: WKWebView) {
            if active {
                webView.setAllMediaPlaybackSuspended(false)
                webView.evaluateJavaScript("window.singBridgeResume && window.singBridgeResume()", completionHandler: nil)
            } else {
                webView.evaluateJavaScript("window.singBridgePause && window.singBridgePause()", completionHandler: nil)
                webView.pauseAllMediaPlayback()
                webView.setAllMediaPlaybackSuspended(true)
            }
        }

        func webView(_ webView: WKWebView, didFinish navigation: WKNavigation!) {
            guard webView.url?.host == Bundle.main.bundleIdentifier else { return }
            updatePlayback(webView)
        }

        func webView(
            _ webView: WKWebView,
            decidePolicyFor navigationAction: WKNavigationAction,
            decisionHandler: @escaping (WKNavigationActionPolicy) -> Void
        ) {
            if navigationAction.targetFrame?.isMainFrame == false {
                decisionHandler(.allow)
                return
            }
            if navigationAction.navigationType == .linkActivated,
               let url = navigationAction.request.url, url.scheme == "https" {
                UIApplication.shared.open(url)
                decisionHandler(.cancel)
                return
            }
            // Only the app's initial local document may navigate the main frame.
            let location = navigationAction.request.url?.absoluteString
            let origin = "https://\(Bundle.main.bundleIdentifier!)/"
            let initial = navigationAction.navigationType == .other && (location == origin || location == "about:blank")
            decisionHandler(initial ? .allow : .cancel)
        }
    }
}
