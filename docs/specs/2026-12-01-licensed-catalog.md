# Licensed song catalog

Supersedes [song search](2026-09-28-song-search.md), [YouTube lyrics selection](2026-09-27-youtube-lyrics.md), [phrase pronunciation](2026-09-28-phrase-pronunciation.md), [pronunciation editing](2026-09-28-pronunciation-editing.md), [hosted pronunciation](2026-09-29-hosted-pronunciation.md), [response evaluation](2026-09-29-response-evaluation.md), [saved practice](2026-09-28-saved-practice.md), [single practice save](2026-10-01-single-practice-save.md), [practice sharing](2026-09-30-practice-sharing.md), and [LRCLIB coverage](2026-09-29-lyrics-coverage.md).
The YouTube practice screen rules in [YouTube player](2026-09-27-youtube-player.md), [timed lyric scrolling](2026-09-28-timed-lyrics-scroll.md), [lyric tap playback](2026-09-28-lyric-tap-seek.md), and [practice controls](2026-09-28-practice-controls.md) still hold.
The **연습** and **내 노래** tabs do not change.
Tracked in #120.

## Why

A build released under my name in the stores cannot show lyrics without a license.
LRCLIB records give no commercial rights, and the lyric inquiries (#17, [publisher replies](../notes/2026-10-19-japan-society-inquiry.md)) show that a license comes per song, from the song's publisher, with conditions.
The first license under review comes with these conditions, and I expect others to be similar:

- No input of the licensed lyrics into external AI services by the app.
- No offline storage or downloading of the lyrics by users.
- A Hangul line under each original line only when the rights holder approves it; otherwise original lyrics only.
- Copyright, writer, and publisher credits inside the app.
- Per-song lyric display counts that can be reported.

On 2026-12-01 I also decided, beyond those conditions:

- Replace LRCLIB with a fixed catalog of licensed songs, and remove LRCLIB from the app entirely, not only from release builds.
- Remove the YouTube search, because the catalog names each song's video.
- Remove the AI pronunciation path, saved practices, and share codes.
- Show catalog lyrics only with an active paid subscription.

## Scope

### Catalog

- The app has a catalog of licensed songs. Each entry has: title, artist, the official YouTube video ID, timed original lines, an optional hand-written Hangul line per original line, a display mode (`original-with-hangul` or `original-only`), and credit text.
- The song list (title, artist, video ID, display mode, credits) is separate from the lyric lines. The app reads lyric lines for one song at a time through one interface, so the lyric source can change without touching the screens.
- How licensed lyrics reach the app is decided before the first licensed song ships, from the final license text: either inside the app, obfuscated so they are not readable as a plain asset, or from a server that checks the song's license state, territory, term, and the user's access before it returns them, with no disk cache. A server also allows a song to be withdrawn without an app update.
  The decision weighs one more point: inside the app, the subscription, territory, and term checks run on the device, so a modified client can bypass them and recover the lyrics, and obfuscation does not prevent that. Choosing in-app delivery accepts that risk; a server, or keys that a server releases per song, avoids it.
- Licensed song data lives in a separate private repository. Lyric text never enters this public repository.
- Development builds and CI use a sample catalog made of original example sentences. A release build fails when the private catalog is missing, so a store build never ships the sample catalog.
- For a song in `original-only` mode, the Hangul lines are not delivered to the app at all.

### Video checks

- Before a song enters the catalog, its video is checked: it is not made for kids, and the embedded player plays it in South Korea on both iOS and Android.
- When a catalog video cannot play, the app stops practice for that song and says so. It never substitutes another video.

### 노래 찾기

- The tab lists the catalog songs. Selecting a song opens the existing YouTube practice screen with that video and its lyrics.
- LRCLIB search, lyric candidate selection, the YouTube Data API search, the `youtubeDataApiKey` configuration, and their tests are removed from the code.

### Pronunciation

- The Hangul line comes only from the catalog. A song in `original-only` mode shows no Hangul line.
- The 음차 generation button, the pronunciation editor, the loopback pronunciation server (`server/`), the native pronunciation bridges, and their tests are removed from the code.

### Saving and sharing

- Saved practices, the single practice save, and share codes are removed.
- At runtime the app does not write lyric text to `localStorage` or to any other storage the user can reach, and offers no export of lyrics. The timing offset for the current song lasts only for the session.
- The update deletes the saved practices that earlier versions stored in `localStorage`, because they hold LRCLIB lyric text and pronunciation layers. A share code from an earlier version opens nothing and shows that sharing has ended.
- After the update, **연습** still plays the bundled sample or the last imported song, and **내 노래** still imports the user's own audio and LRC files.

### Credits

- The practice screen shows the current song's credit text in its song information area, next to the lyrics.
- A credits screen lists each catalog song with its credit text. It is reachable from the practice screen and from the app's settings or information area.
- The first license's revised terms (2026-12-01) accept credits in either place; showing them in both keeps each song covered whichever place a later license names.

### Subscription

- Catalog lyrics show only while the user has an active monthly subscription. Without one, the catalog and the player still work and the lyric area shows a subscription prompt.
- The store price and the billing library are decided in a follow-up spec.

### Display counts

- The app counts lyric displays per song and sends the counts through an analytics SDK. Total app MAU comes from App Store Connect and Google Play Console, separately from these counts.
- Provisional unit: one display per song for each playback session in which the lyrics were visible. The unit affects the royalty above the MAU cap, so the follow-up spec lists the cases (lyrics read and closed before playback, pause, section repeat, closing and reopening the same song) and confirms them with the rights holder in writing before the unit is final.
- Resent counts are deduplicated. Lyric text never appears in analytics events, logs, or crash reports.
- This is the last step before release; the SDK choice is decided in the same follow-up spec.

### Project scope text

- `AGENTS.md`, `CLAUDE.md`, and `README.md` change from the LRCLIB and OpenAI prototype to the licensed catalog, including the analytics SDK and the subscription.

## Delivery order

1. Catalog with the lyric source interface, sample catalog, catalog list on **노래 찾기**, video failure handling, and credits; LRCLIB and YouTube search removed.
2. AI pronunciation path, saving, and sharing removed, with the deletion of earlier saved practices.
3. Subscription (follow-up spec).
4. Display counts (follow-up spec).

Issues for the AI pronunciation path (#21, #50, #51, #52, #53) become obsolete with this decision and are closed as not planned when this spec merges, each with a pointer to #120. The Spanish pronunciation experiment (#23) is already closed.

## Acceptance

- A development build without the private catalog shows only the sample catalog, a release build without it fails, and `rg` over the repository finds no licensed lyric text.
- After updating from an earlier version, no saved practice remains in `localStorage`, and an old share code opens nothing.
- With the lyric source returning nothing, the practice screen still plays the video and shows no lyrics.
- On Android and iOS, **노래 찾기** lists the catalog, a selected song plays with synchronized lyrics, and the Hangul line follows the song's display mode.
- No request to `lrclib.net`, the YouTube Data API, or the pronunciation server is made, and no lyric text appears in `localStorage` after playing a song.
- The practice screen shows the playing song's credit text, and the credits screen shows each catalog song's credit text.
- `./gradlew :shared:jvmTest`, `node --test tools/test-youtube.mjs`, the Android debug build and lint, and the iOS simulator build pass.

## Correction (2026-12-03)

The personal-file practice tab is now named **파일 연습** (previously **연습**), with no change to its scope or behavior.
Catalog practice now moves to the previous or next phrase instead of seeking backward or forward by five seconds (PR #130).
