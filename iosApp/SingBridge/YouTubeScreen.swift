import SwiftUI
import WebKit
import PostHog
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
        let publicKey = Bundle.main.object(forInfoDictionaryKey: "RevenueCatPublicKey") as? String ?? ""
        let postHogToken = (Bundle.main.object(forInfoDictionaryKey: "PostHogProjectToken") as? String ?? "")
            .trimmingCharacters(in: .whitespacesAndNewlines)
        let postHogHost = (Bundle.main.object(forInfoDictionaryKey: "PostHogHost") as? String ?? "")
            .trimmingCharacters(in: .whitespacesAndNewlines)
        let preview = publicKey.isEmpty
        if !preview {
            context.coordinator.enableBilling(webView, publicKey: publicKey)
            if !postHogToken.isEmpty {
                context.coordinator.enableAnalytics(webView, projectToken: postHogToken, host: postHogHost)
            }
        }
        webView.loadHTMLString(
            YouTubeEmbedKt.youtubeEmbedHtml(appId: appId, samplePreview: preview),
            baseURL: URL(string: "https://\(appId)/")!
        )
        return webView
    }

    func updateUIView(_ webView: WKWebView, context: Context) {
        context.coordinator.active = active
        context.coordinator.updatePlayback(webView)
    }

    static func dismantleUIView(_ webView: WKWebView, coordinator: Coordinator) {
        coordinator.disableBilling(webView)
        webView.pauseAllMediaPlayback()
        webView.setAllMediaPlaybackSuspended(true)
        webView.stopLoading()
        webView.navigationDelegate = nil
        webView.loadHTMLString("", baseURL: nil)
    }

    final class Coordinator: NSObject, WKNavigationDelegate, WKScriptMessageHandler {
        private static var configuredPostHogToken: String?
        var active = false
        private var subscription: CatalogStoreSubscription?
        private var displayReporter: CatalogDisplayReporter?
        private weak var billingAlert: UIAlertController?

        func enableBilling(_ webView: WKWebView, publicKey: String) {
            subscription = CatalogStoreSubscription(
                publicKey: publicKey,
                android: false,
                evaluate: { [weak webView] script in
                    webView?.evaluateJavaScript(script, completionHandler: nil)
                },
                confirm: { [weak self, weak webView] price in
                    guard let self, self.active,
                          let presenter = webView?.window?.rootViewController,
                          presenter.presentedViewController == nil else {
                        self?.subscription?.completePurchaseConfirmation(accepted: false)
                        return
                    }
                    let alert = UIAlertController(
                        title: "월간 구독",
                        message: "매월 \(price) · 해지하기 전까지 자동으로 갱신돼요. App Store에서 구독을 관리할 수 있어요.",
                        preferredStyle: .alert
                    )
                    alert.addAction(UIAlertAction(title: "취소", style: .cancel) { [weak self] _ in
                        self?.subscription?.completePurchaseConfirmation(accepted: false)
                    })
                    alert.addAction(UIAlertAction(title: "계속", style: .default) { [weak self] _ in
                        guard let self else { return }
                        self.subscription?.completePurchaseConfirmation(accepted: self.active)
                    })
                    self.billingAlert = alert
                    presenter.present(alert, animated: true)
                }
            )
            webView.configuration.userContentController.add(self, name: "singBridgeBilling")
        }

        func enableAnalytics(_ webView: WKWebView, projectToken: String, host: String) {
            if Self.configuredPostHogToken != projectToken {
                let config = PostHogConfig(
                    projectToken: projectToken,
                    host: host.isEmpty ? PostHogConfig.defaultHost : host
                )
                config.captureApplicationLifecycleEvents = false
                config.captureScreenViews = false
                config.captureElementInteractions = false
                config.captureSwiftUIElementInteractions = false
                config.capturePushNotificationSubscriptions = false
                config.capturePushNotificationOpened = false
                config.enableSwizzling = false
                config.sessionReplay = false
                config.preloadFeatureFlags = false
                config.sendFeatureFlagEvent = false
                config.setBeforeSend { event in
                    guard let properties = CatalogDisplayAnalyticsKt.outgoingDisplayProperties(
                        eventName: event.event,
                        properties: event.properties
                    ) else { return nil }
                    event.properties = properties
                    return event
                }
                PostHogSDK.shared.setup(config)
                Self.configuredPostHogToken = projectToken
            }
            displayReporter = CatalogDisplayReporter(platform: "ios") { event in
                PostHogSDK.shared.capture(event.name, properties: event.properties())
            }
            webView.configuration.userContentController.add(self, name: "singBridgeAnalytics")
        }

        func disableBilling(_ webView: WKWebView) {
            subscription?.dispose()
            subscription = nil
            displayReporter = nil
            billingAlert?.dismiss(animated: false)
            webView.configuration.userContentController.removeScriptMessageHandler(forName: "singBridgeBilling")
            webView.configuration.userContentController.removeScriptMessageHandler(forName: "singBridgeAnalytics")
        }

        func userContentController(_ userContentController: WKUserContentController, didReceive message: WKScriptMessage) {
            let origin = message.frameInfo.securityOrigin
            guard message.frameInfo.isMainFrame,
                  origin.protocol == "https", origin.host == Bundle.main.bundleIdentifier,
                  origin.port == 0 || origin.port == 443,
                  let command = message.body as? String else { return }
            if message.name == "singBridgeBilling" {
                subscription?.receive(message: command, interactive: active)
            } else if message.name == "singBridgeAnalytics" {
                _ = displayReporter?.receive(message: command)
            }
        }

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
