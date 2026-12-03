# Licensed catalog subscription

Draft for approval under [#120](https://github.com/AndrewDongminYoo/sing_bridge/issues/120).
This specifies the subscription step of the [licensed catalog](2026-12-01-licensed-catalog.md).

## Approved product

Offer one auto-renewing monthly subscription at ₩4,900 in the Korean storefront.
Use Apple In-App Purchase and Google Play Billing through RevenueCat KMP.
Map the two store products to one catalog lyrics entitlement.
Show the store's localized price, billing interval, and renewal terms before opening the native purchase sheet.

## Access

Keep the catalog, song credits, and official YouTube player available to everyone.
Show a subscription prompt in the lyric area until the app confirms an active catalog lyrics entitlement.
Start a song's lyric request only after confirming access.
On entitlement loss, cancel any outstanding lyric request and clear the displayed and in-memory lyrics for the current session.
Preserve access through the paid period when auto-renewal is turned off.
Refresh entitlement state after purchase, restore, foregrounding, and before requesting a protected song.
Show a retry action if access cannot be confirmed and keep the player usable.

Keep purchase and entitlement handling in the native app boundary.
If the license calls for server delivery, the server must authenticate the requester and confirm the entitlement, territory, and license term before releasing lyrics.
Limit data sent to RevenueCat to billing data and the identifiers needed to associate purchases.
The [catalog spec](2026-12-01-licensed-catalog.md#catalog) owns production delivery and the sample-only release guard.

## Approved first-release restore policy

Use RevenueCat's anonymous App User ID and require no SingBridge account or app sign-in.
Offer **구매 복원** so users can restore after reinstalling or on another device using the store account that made the purchase.
Restore App Store purchases on iOS and Google Play purchases on Android, each within the original purchasing account.
Leave cross-store access and SingBridge account and session management outside the first release.

## Acceptance

- A user without an active subscription can browse the catalog, see credits, and play the official video while the lyric area offers the one monthly product.
- A completed sandbox purchase grants access to the active song; pending, cancelled, or failed purchases leave the lyrics gated.
- On each platform, restoring an active sandbox purchase after reinstall and on another device with the same store account grants access without a second charge or SingBridge sign-in.
- With a fresh install, a different store account or a purchase from the other store leaves the lyrics gated. An expired or refunded purchase leaves the player usable and the lyrics gated.
- Losing access while a lyric request is pending prevents the late response from rendering. Losing access while lyrics are visible clears them without replacing the video.
- Development tests use the original sample and simulated entitlement states. The existing release guard rejects sample-only builds.

[RevenueCat KMP setup](https://www.revenuecat.com/docs/getting-started/installation/kotlin-multiplatform), [purchase restoration](https://www.revenuecat.com/docs/getting-started/restoring-purchases), and [customer identity](https://www.revenuecat.com/docs/customers/identifying-customers) describe the SDK boundaries used by this spec.
