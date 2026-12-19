# Licensed catalog display counts

Draft for approval under [#120](https://github.com/AndrewDongminYoo/sing_bridge/issues/120).
Merging this spec approves the behavior below, not the start of implementation.
This specifies the display-counts step of the [licensed catalog](2026-12-01-licensed-catalog.md).

## Approved SDK and boundary

Use PostHog's native Android and iOS SDKs behind a thin native analytics bridge alongside the existing subscription bridge.
Disable automatic capture (screen views, element taps, app lifecycle events, and session replay) so only the explicit lyric display event leaves the device.
Use PostHog's anonymous per-install `distinct_id` without SingBridge accounts, sign-in, or App Tracking Transparency.
Source total app MAU from App Store Connect and Google Play Console, separate from PostHog per-song display counts.

Keep analytics out of the practice critical path: offline queues, SDK errors, or missing connectivity never block video playback, lyric display, or subscription access.
Do not send events to production PostHog from sample-preview builds or automated tests; route them to a no-op or test sink instead.
Keep the sample-only release guard unchanged, and fail release builds if production PostHog configuration is missing.

## Provisional counting unit

Provisional unit: one display per catalog song for each practice session in which the official YouTube video plays while the song's licensed lyrics are visible.
Because the counting unit affects royalty reporting above the MAU cap, confirm these cases with the rights holder in writing before the unit is final.

| Case                                                                                                                             | Count        | Notes                                                        |
| -------------------------------------------------------------------------------------------------------------------------------- | ------------ | ------------------------------------------------------------ |
| Lyrics load and are read, then the screen closes before playback starts                                                          | 0            | No playback occurred                                         |
| Playback starts while licensed lyrics are visible                                                                                | 1            | Counted once for the session                                 |
| Playback runs with lyrics hidden (`가사 숨기기`) for the entire session                                                          | 0            | Lyrics were never visible during playback                    |
| Playback starts with lyrics hidden, then the user reveals lyrics (`가사 보기`) while playing or resumes playback after revealing | 1            | Counted once when playback and visible lyrics first coincide |
| Pause and resume within the same practice session                                                                                | 0 additional | Remains 1 for the session                                    |
| Phrase tap, previous/next phrase, timing adjustment, or song repeat (`곡 반복`) within the same session                          | 0 additional | Remains 1 for the session                                    |
| Opening credits or the timing dialog and returning to the same session                                                           | 0 additional | Remains 1 for the session                                    |
| Returning to **노래 찾기** and reopening the same song                                                                           | 1 new        | Starts a new practice session with a new `display_id`        |
| Video failure, wrong-video substitution, inactive/revoked subscription before lyrics render, or empty lyric payload              | 0            | No licensed lyrics displayed with valid playback             |
| Personal-file practice (**파일 연습**) and **내 노래** imports                                                                   | 0            | Out of scope; never counted or sent                          |

## Event schema and deduplication

Emit one event name: `catalog_lyric_displayed`.
Include only these properties:

- `display_id`: UUID generated once when the current practice session first qualifies.
- `song_id`: catalog song identifier (`[a-z0-9-]+`).
- `display_mode`: `original-only` or `original-with-hangul`.
- `platform`: `android` or `ios`.

The PostHog SDKs add device, OS, and app properties to every event, so the app removes them before an event is queued.
Two PostHog control properties accompany the four above: `$geoip_disable` stops location lookup, and `$process_person_profile` keeps events anonymous.
Enable **Discard client IP data** in each PostHog project, because the server otherwise stores the request's IP address.

Never include lyric text, Hangul transliteration text, user input, or personal-file metadata in analytics events, logs, or crash reports.

Each practice session dispatches `catalog_lyric_displayed` at most once across the WebView-to-native bridge.
PostHog's native SDKs queue events locally when offline and retry with the original event UUID so retried deliveries are deduplicated on ingestion.
For monthly royalty reports, aggregate `COUNT(DISTINCT display_id)` grouped by `song_id` and calendar month (using the reporting timezone confirmed in the license contract) so retries that cross a UTC day boundary cannot double-count a session.

## Acceptance

- Playing a catalog song with visible licensed lyrics emits exactly one `catalog_lyric_displayed` event containing `display_id`, `song_id`, `display_mode`, and `platform`.
- Closing the screen before playback starts, playing with lyrics hidden for the entire session, or hitting a subscription gate, video failure, or empty lyric payload emits zero events.
- Pausing and resuming, tapping phrases, moving between phrases, adjusting lyric timing, repeating the song, or opening and closing credits within the same session emits no second event.
- Returning to **노래 찾기** and reopening the same song starts a new session and emits one new event with a distinct `display_id` once playback and visible lyrics coincide.
- Retrying or resending an event with the same `display_id` counts as one display in deduplicated aggregation.
- No lyric text, Hangul line, or **파일 연습** / **내 노래** activity appears in analytics payloads, logs, or crash reports.
- Sample-preview builds and automated tests do not send events to production PostHog, and release builds fail when production PostHog configuration is missing.
- `./gradlew :shared:jvmTest`, `node --test tools/test-youtube.mjs tools/test-release-guard.mjs`, Android debug build and lint, and the iOS simulator build pass, and a native check confirms one deduplicated event arrives in a non-production PostHog project from Android and iOS.
