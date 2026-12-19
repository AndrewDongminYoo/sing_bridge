# iOS store sandbox and display count verification

Checks performed on 2026-12-19 KST for the [subscription spec](../specs/2026-12-03-catalog-subscription.md) and the [display counts spec](../specs/2026-12-04-catalog-display-counts.md), under [#120](https://github.com/AndrewDongminYoo/sing_bridge/issues/120).

## Setup

- Source: `main` at `f6bc71a`, Debug build 0.1.0 (1) for `kr.donminzzi.singbridge`.
- Device: a physical iPhone 16 Pro on iOS 27.2.1, signed with the team's wildcard development profile.
- Store product: `kr.donminzzi.singbridge.lyrics.monthly`, one month, ₩4,900, South Korea only, not submitted for review.
- RevenueCat: the product is attached to `catalog_lyrics` and to the monthly package of the current offering. The restore behavior is **Transfer to new App User ID**.
- PostHog: a US Cloud project that holds no production data.
- Content: the original demo only.

The wildcard profile and the missing App Review screenshot did not prevent the sandbox purchase.

## Subscription results

| Check                                         | Result                                                                                                                      |
| --------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------- |
| Sandbox purchase                              | Passed. RevenueCat recorded one new App Store sandbox subscription in South Korea and no live transaction.                  |
| Access after purchase                         | Passed. The lyrics appeared, and playback and the current-phrase highlight worked.                                          |
| Relaunch                                      | Passed. The lyrics appeared without another purchase.                                                                       |
| Automatic renewal                             | Passed. Two sandbox renewals were recorded, five minutes apart, and access continued.                                       |
| Restore after deleting and reinstalling       | Passed. The lyrics were available on the new install under a new anonymous ID, and no second new subscription was recorded. |
| Closing the purchase sheet without buying     | Not recorded.                                                                                                               |
| Restore on another device, same store account | Not tested.                                                                                                                 |
| Restore with a different store account        | Not tested.                                                                                                                 |
| Access removed after expiry or refund         | Not tested.                                                                                                                 |

RevenueCat already showed the subscription under a new anonymous ID right after the reinstall, before the restore was confirmed.
This run therefore does not show whether **구매 복원** alone moved the purchase.

## Display count results

Three playback sessions with visible lyrics produced exactly three `catalog_lyric_displayed` events, each with a different `display_id`.
The first event carried the expected `song_id`, `display_mode`, and `platform` values and no lyric text.

Events took several minutes to appear in the PostHog activity list; the first one took about eight.
A temporary local build with SDK logging confirmed that the app sent the event and that the server accepted it, so an empty list shortly after playback does not mean that the event was lost.

### Open finding: extra properties

The spec allows only `display_id`, `song_id`, `display_mode`, and `platform`.
The stored events also contain properties that the SDK and PostHog add, including the IP address, an approximate location, the device model, and the OS version.
Remove the SDK properties in the app and disable IP storage in the PostHog project before release.

## Not covered

- Android store and analytics checks wait for the production catalog.
- The counting unit still needs written confirmation from the rights holder.
