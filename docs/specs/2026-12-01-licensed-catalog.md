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

- The app ships a catalog of licensed songs. Each entry has: title, artist, the official YouTube video ID, timed original lines, an optional hand-written Hangul line per original line, a display mode (`original-with-hangul` or `original-only`), and credit text.
- The release catalog lives in a separate private repository and is read at build time from a local path, in the same way as `youtubeDataApiKey` from `local.properties`. Lyric text never enters this public repository.
- Without the private catalog, the build uses a sample catalog made of original example sentences. CI and contributors use the sample catalog.
- The lyric text in the built app is obfuscated, so it is not readable as a plain asset.

### 노래 찾기

- The tab lists the catalog songs. Selecting a song opens the existing YouTube practice screen with that video and its lyrics.
- LRCLIB search, lyric candidate selection, the YouTube Data API search, the `youtubeDataApiKey` configuration, and their tests are removed from the code.

### Pronunciation

- The Hangul line comes only from the catalog. A song in `original-only` mode shows no Hangul line.
- The 음차 generation button, the pronunciation editor, the loopback pronunciation server (`server/`), the native pronunciation bridges, and their tests are removed from the code.

### Saving and sharing

- Saved practices, the single practice save, and share codes are removed.
- At runtime the app does not write lyric text to `localStorage` or to any other storage the user can reach, and offers no export of lyrics. The timing offset for the current song lasts only for the session.

### Credits

- The practice screen shows the current song's credit text in its song information area, next to the lyrics.
- A credits screen lists each catalog song with its credit text. It is reachable from the practice screen and from the app's settings or information area.
- The first license's revised terms (2026-12-01) accept credits in either place; showing them in both keeps each song covered whichever place a later license names.

### Subscription

- Catalog lyrics show only while the user has an active monthly subscription. Without one, the catalog and the player still work and the lyric area shows a subscription prompt.
- The store price and the billing library are decided in a follow-up spec.

### Display counts

- The app counts lyric displays per song and sends the counts through an analytics SDK.
- Provisional unit: one display per song for each playback session in which the lyrics were visible. The unit affects the per-display royalty, so the follow-up spec confirms it with the rights holder before it is final.
- This is the last step before release; the SDK choice is decided in the same follow-up spec.

### Project scope text

- `AGENTS.md`, `CLAUDE.md`, and `README.md` change from the LRCLIB and OpenAI prototype to the licensed catalog, including the analytics SDK and the subscription.

## Delivery order

1. Catalog, sample catalog, catalog list on **노래 찾기**, and credits screen; LRCLIB and YouTube search removed.
2. AI pronunciation path, saving, and sharing removed.
3. Subscription (follow-up spec).
4. Display counts (follow-up spec).

Issues for the AI pronunciation path (#21, #23, #50, #51, #52, #53) become obsolete with this decision and are closed as not planned when this spec merges, each with a pointer to #120.

## Acceptance

- A build without the private catalog shows only the sample catalog, and `rg` over the repository finds no licensed lyric text.
- On Android and iOS, **노래 찾기** lists the catalog, a selected song plays with synchronized lyrics, and the Hangul line follows the song's display mode.
- No request to `lrclib.net`, the YouTube Data API, or the pronunciation server is made, and no lyric text appears in `localStorage` after playing a song.
- The practice screen shows the playing song's credit text, and the credits screen shows each catalog song's credit text.
- `./gradlew :shared:jvmTest`, `node --test tools/test-youtube.mjs`, the Android debug build and lint, and the iOS simulator build pass.
