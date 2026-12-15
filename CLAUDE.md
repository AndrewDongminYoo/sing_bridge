# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

`AGENTS.md` owns project scope, workflow rules, and the check commands; `README.md` owns user-facing behavior, prerequisites, and native build commands.
This file adds only what those two do not say.

@AGENTS.md

## Running a single test

```bash
./gradlew :shared:jvmTest --tests 'io.github.andrewdongminyoo.singbridge.LrcParserTest'
node --test --test-name-pattern="old share messages" tools/test-youtube.mjs
```

The offline pronunciation reference tool is its own npm package; CI runs it, but the `AGENTS.md` check list does not.
Its commands are in `tools/pronunciation-quality/README.md`.

## Architecture

The app has two practice surfaces built on different technologies.

### Local practice: Compose

The **파일 연습** and **내 노래** tabs are Compose Multiplatform screens in `shared/src/commonMain`.
`PracticeSession` holds line highlighting, seeking, and repeat decisions against the `AudioPlayer` interface, which `AndroidAudioPlayer` (Media3) and `IosAudioPlayer` (AVPlayer) implement.
`commonTest` drives `PracticeSession` with a controlled `AudioPlayer`, so practice behavior is tested on the JVM target without a device.
`SongLibrary` switches between the bundled sample and an imported song; the platform hosts own file picking and persistence (`androidApp/.../LastSongStore.kt`, `iosApp/SingBridge/LastSongStore.swift`, `SongImporter.swift`).

### Catalog practice: one WebView page stored in Kotlin strings

The **노래 찾기** tab is a shared HTML/JS page, not Compose.
`YouTubeEmbed.kt` assembles `YouTubeCatalog.kt` and `YouTubeLyrics.kt` into the native WebView at the existing HTTPS app origin.
The catalog fragment owns metadata, original demo timestamps, and the asynchronous `catalogLyricSource.load(songId, signal)` boundary.
The lyric fragment owns rendering, scrolling, line seeking, and session-only timing adjustment.
A session object gates lyric responses, player callbacks, and timeouts; returning to the catalog invalidates it.

`tools/test-youtube.mjs` assembles the raw fragments in their shipped order and runs them with a controlled DOM, player, clock, and storage spy.
It imports `tools/test-catalog.mjs` for source validation.
Keep each fragment's HTML as its first raw string literal.
The catalog's second raw string holds its sample timeline JSON; the HTML builder escapes that data and inserts the catalog after the other page fragments.
JVM tests also inspect the Kotlin-assembled page.

The catalog entries use the confirmed original demo video; entries without a video remain unavailable.
`tools/generate_catalog_demo.py` produces matching local media from the source timeline.
Actual private lyric delivery remains undecided.
The shared `verifyReleaseCatalog` task rejects Release frameworks, and Android has an app-level fallback when that task is excluded.
The Xcode script separately rejects Release builds and Archives, including Debug-configured Archives, before invoking Gradle.
See the README for the actual Android and iOS Archive checks.

### Migration of earlier practice data

Keep the WebView's app-ID HTTPS base URL and DOM storage enabled so upgrades can remove the retired keys.
The store app ID became `kr.donminzzi.singbridge` before the first store upload; builds with the former ID install as a separate app, so their data is not migrated.
The Kotlin packages and Android namespace keep `io.github.andrewdongminyoo.singbridge`.
The shared page attempts the bounded cleanup on each page load so an unavailable store can be retried without blocking practice.

### Tab hosting

The bottom tabs are assembled natively on each platform, not in Compose.
Android `MainActivity` switches between native views and uses the Compose `AppNavigationBar` only for the bar.
iOS `SingBridgeApp.swift` builds a `UITabBarController` from the SwiftUI `YouTubeScreen`, `MainViewController(tabbed: true)`, and `ImportViewController`, in that order.
Both hosts name the tab positions (`SEARCH_TAB`/`PRACTICE_TAB`, `searchTab`/`practiceTab`), and the order must match `AppNavigationBar`.

## Docs

Features are documented by dated slug across `docs/specs/`, `docs/plans/`, and `docs/notes/` (for example `2026-09-29-main-navigation.md` in all three, with the note suffixed `-verification`); a few features lack one of the three or use different dates.
Read the matching spec before changing a feature's behavior, and record checks actually performed in a new note.
