# Licensed catalog step 1 implementation plan

> **For agentic workers:** Use `superpowers:executing-plans` to implement this plan task by task after approval.
> Status: approved for implementation on 2026-12-01 with the session, Archive, and original-demo checks below.

**Goal:** Replace song and lyric search with an original sample catalog that opens the existing practice player and displays song credits.

**Architecture:** Keep the existing shared WebView page and native player hosts.
Separate catalog metadata from lyric loading behind one asynchronous page interface, initially backed only by original demonstration content.
Keep local Compose practice and its `AudioPlayer` contract unchanged.

**Tech stack:** Existing Kotlin Multiplatform, HTML/JavaScript, Android WebView, WKWebView, Gradle, Node 22+, and Trunk; no new dependency.

**Spec:** [Licensed song catalog](../specs/2026-12-01-licensed-catalog.md), delivery step 1; tracked by #120.

## Scope and approval

This is one implementation increment, not completion of #120 or readiness for store distribution.
The approved behavior is recorded in PR #121.
Implementation, commits, and external publication require the applicable conversation authorization; this document does not grant them.
Use the main workspace and implement sequentially.
Use `clean-docs` formatting conventions for this plan and documentation changes.

Read the spec, this plan, and `CLAUDE.md` before execution.
The current baseline is commit `8019cc1`; its CI succeeded, and `node --test tools/test-youtube.mjs` passed 165 tests during planning.
Recheck Git status, open PRs, and issue ownership before editing.

## Global constraints

- Licensed song data lives in a separate private repository. Lyric text never enters this public repository.
- Development builds and CI use a sample catalog made of original example sentences.
- For a song in `original-only` mode, the Hangul lines are not delivered to the app at all.
- When a catalog video cannot play, the app stops practice for that song and says so. It never substitutes another video.
- Lyric text never appears in analytics events, logs, or crash reports.
- The **연습** and **내 노래** tabs do not change.
- Preserve the current player controls, timing adjustment limits, cancellation, foreground pause, and lyric scrolling behavior.
- Use Korean UI copy and English code and documentation, except intentional original demonstration sentences.
- Run native builds and device checks sequentially after checking machine load and installed prerequisites.

### Boundary with later steps

Step 1 disconnects AI pronunciation, saved-practice, and sharing scripts from the catalog page and stops registering their native bridges for that page.
It does not delete `server/`, the bridge implementations, pronunciation evaluation tools, or the legacy persistence implementation files.
Their complete removal and migration of old saved practices belong to step 2.
Do not load old saved entries, send them to LRCLIB, write new catalog lyrics to storage, or restore them into the new page.
Retain DOM storage availability until step 2 can delete the old key at the existing HTTPS origin.

Subscription and display counting remain follow-up specs.
Actual licensed lyric delivery remains undecided; this step must not introduce a private-data format, an obfuscation scheme, a backend, or a public catalog download endpoint.
The sample implementation cannot authorize a production release.
Release entry points fail with a clear missing-production-catalog error until a real source and its release checks are implemented in a subsequent approved change.
An arbitrary file or build flag must not turn that failure into a sample release.

## Review focus

1. A late lyric response, ready/error callback, or timeout for song A arrives after selecting B or returning to the catalog: it cannot change the current screen or player (task 2).
2. Source text contains HTML, a script closing tag, quotes, or line separators: display it as text without executing it (tasks 1 and 2).
3. A player error arrives after readiness or after a lyric response: stop the selected practice and never restore another video (task 2).
4. A long credit or larger text fills a small screen: retain usable lyric space and reachable navigation (task 3).
5. A previous build or explicit task invocation bypasses the release check: reject sample releases at actual Android and iOS build entry points (task 4).

## File ownership

Paths below are relative to the repository root.
`shared/src/commonMain/kotlin/io/github/andrewdongminyoo/singbridge/` is the existing shared page source directory.

| Files                                                                                          | Responsibility                                                            |
| ---------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------- |
| `shared/src/commonMain/kotlin/io/github/andrewdongminyoo/singbridge/YouTubeCatalog.kt` (new)   | Sample metadata, isolated sample lyric source, catalog and credits markup |
| `shared/src/commonMain/kotlin/io/github/andrewdongminyoo/singbridge/YouTubeEmbed.kt`           | Page composition, catalog selection, player lifecycle, screen navigation  |
| `shared/src/commonMain/kotlin/io/github/andrewdongminyoo/singbridge/YouTubeLyrics.kt`          | Source-independent timed lines, manual Hangul rendering, session offset   |
| `shared/src/commonMain/kotlin/io/github/andrewdongminyoo/singbridge/YouTubeSearch.kt` (remove) | Obsolete YouTube Data API integration                                     |
| `shared/src/commonTest/kotlin/io/github/andrewdongminyoo/singbridge/YouTubeEmbedTest.kt`       | Actual assembled page, identity and interpolation checks                  |
| `tools/test-youtube.mjs`                                                                       | Page behavior, source fixtures, player and storage spies                  |
| `androidApp/src/main/kotlin/io/github/andrewdongminyoo/singbridge/YouTubePlayerView.kt`        | Disconnect pronunciation and sharing registrations                        |
| `iosApp/SingBridge/YouTubeScreen.swift`                                                        | Disconnect pronunciation and sharing registrations                        |
| `shared/build.gradle.kts`, `androidApp/build.gradle.kts`                                       | Remove generated search key and guard release build tasks                 |
| `.github/workflows/ci.yml`                                                                     | Exercise missing-catalog release rejection before heavy builds            |
| `AGENTS.md`, `CLAUDE.md`, `README.md`                                                          | Describe the implemented increment and remaining release gates            |

Keep unrelated dependency constraints, locks, local import code, and archived specs unchanged.
Change `iosApp/project.yml` only if inspection proves its existing Gradle framework build entry point does not reach the shared release guard; regenerate the ignored Xcode project instead of editing it.

## Task 1: Introduce the sample catalog and lyric source contract

**Files:** Create `YouTubeCatalog.kt`; update the shared page assembly test and `tools/test-youtube.mjs` from the ownership table.

**Interfaces:**

- Kotlin: `internal fun youtubeCatalogHtml(): String` returns the fragment, with HTML/JS in the first raw string as required by the current Node harness.
- JavaScript metadata: `CatalogSong = { id, title, artist, videoId, displayMode, credits }`, fields are strings except `videoId`, which is null while the original demo awaits upload; `displayMode` is `original-only` or `original-with-hangul`.
- JavaScript source: `catalogLyricSource.load(songId, signal) -> Promise<CatalogLyrics | null>`.
- JavaScript payload: `CatalogLyrics = { songId, lines: [{ time, text, hangul? }] }`; time is seconds from video start and matches the current renderer.
- `catalogSongs` contains metadata only; the source owns its separate sample payloads, reads one song per call, and returns fresh data.

- [ ] Add failing tests for metadata without lyric fields, unknown IDs returning null, abort rejection, and original-only payloads containing no Hangul property or hidden pronunciation data.
- [ ] Add tests for duplicate IDs, invalid video IDs, non-finite or negative timestamps, descending timestamps, and mismatched response song IDs; reject these inputs without showing partial lyrics.
- [ ] Implement two original demonstration entries, one for each display mode, with explicit demonstration labels and attribution that does not imply licensing of a commercial song.
      Bound each returned song to 1,000 rows, 2,000 UTF-16 code units per text field, and 2 MiB serialized payload; test rejection at each boundary.
      These are implementation limits, not publisher terms.
- [ ] Keep sample text in the source fragment rather than interpolating unescaped data into executable markup.
      Include `</script>`, markup, quotes, and Unicode line separators in hostile test fixtures; assert no extra script or element is created.
- [ ] Produce one short original local demo with spoken example sentences and a shared timeline for both display modes.
      The operator approved local production and deferred upload separately.
      Until that exact demo is uploaded, sample metadata has no video ID and the app shows an unavailable message; never substitute an unrelated video.
      Use the same original timeline for deterministic player tests and local media checks.
      After upload, record the video ID, source URL, kids-status evidence, region, and native playback results; live YouTube phrase seeking stays unverified until then.
- [ ] Run `node --test tools/test-youtube.mjs` and `./gradlew :shared:jvmTest`; new contract tests must fail before implementation and pass afterward.

The page source interface is intentionally local to the existing WebView runtime.
A future native or server adapter can implement the same asynchronous call without changing screen code; do not build such an adapter now.

## Task 2: Replace discovery and connect synchronized practice

**Files:** Modify `YouTubeEmbed.kt`, `YouTubeLyrics.kt`, both native host files, both page test files, and `shared/build.gradle.kts`; remove `YouTubeSearch.kt`.

**Interfaces:**

- Consume task 1 metadata and `catalogLyricSource.load`.
- Preserve `youtubeEmbedHtml(appId: String): String` for the native hosts.
- Replace the internal key-bearing builder with `buildYoutubeEmbedHtml(appId: String): String`.
- Page entry: `openCatalogSong(songId) -> Promise<void>` owns the selected song, request controller, and generation token.
- Renderer entry: `applyCatalogLyrics(song, payload) -> void` consumes validated lines and sets display mode and session offset.

- [ ] Add failing tests for selecting each display mode, an empty source that leaves video playback usable, a rejected source with no stale lyrics, and switching songs while a prior request is unresolved.
- [ ] Replace discovery search and arbitrary-link playback with the catalog list; remove LRCLIB candidate UI, ranking, requests, and YouTube Data API code and tests.
      Keep page origin validation, official player controls, and the existing local practice tabs.
- [ ] Load the selected song with an AbortController and the existing 15-second request deadline.
      Apply lyrics only for the current selection; keep a ready payload pending if the player is not ready yet, and discard it after selection change or player failure.
      Clear prior lyrics and offset immediately on selection change.
      Invalidate the session on selection change and return to the catalog; gate lyric responses, request timeouts, player ready/error/state callbacks, and player readiness timeouts on the same session.
      Add explicit tests that A error after A → B leaves B playing, and B lyrics after returning to the catalog cannot reopen practice.
- [ ] Reuse `renderTimedLyrics`, `refreshLyrics`, and scrolling behavior with catalog lines; render original and optional manual Hangul through text nodes.
      Keep seek, repeat, hide/show lyrics, signed offset, and blank-line timing semantics under their existing tests.
      Remove calls to pronunciation, save, and share functions rather than replacing them with empty compatibility stubs.
- [ ] Stop injecting the library and pronunciation fragments and remove their controls from the active page.
      Remove native registration, attachment, configuration, and close calls that exist solely for those fragments; retain the unused implementation files for step 2.
      Remove the now-unused imports introduced by this disconnection.
- [ ] Replace previous-video recovery with selected-song failure handling: pause or destroy the failing player, clear lyrics, disable seek and timing controls, and show a Korean error with a route back to the catalog.
      No timeout or late callback may reopen a previous video or repopulate failed-song lyrics.
- [ ] Remove `generateYouTubeConfig`, its source-directory registration, and `youtubeDataApiKey` usage; never read or print `local.properties` credentials during verification.
- [ ] Update the Node harness to execute the catalog fragment in shipped order and distinguish retained legacy-module tests from active-page tests until step 2 deletes the modules.
      Test the assembled page with fetch, localStorage reads/writes/deletes, and pronunciation/share transport spies: selecting and practicing a sample must invoke none of them.
- [ ] Run `node --test tools/test-youtube.mjs` and `./gradlew :shared:jvmTest`.
      Inspect the assembled HTML in the JVM test for absent search URLs, API key placeholders, and legacy script fragments; do not use only a source-text grep as proof.

## Task 3: Add song credits and accessible navigation

**Files:** Modify `YouTubeCatalog.kt`, `YouTubeEmbed.kt`, `YouTubeLyrics.kt`, and `tools/test-youtube.mjs`.

**Interfaces:** `showCredits() -> void` and `closeCredits() -> void` use task 1 metadata and remember the invoking screen and control.

- [ ] Add failing tests for current-song credits, all-song credits, empty catalog state, hostile credit text, and return focus after closing credits.
- [ ] Display the current song's credit text beside the lyric area, including when the lyric source is empty or unavailable.
      Add a separate credits view listing every catalog entry, reachable from practice and an app information area on the discovery screen.
- [ ] Pause playback when opening credits; returning must not autoplay.
      Preserve the selected song and session offset, use text nodes for credits, and keep back navigation and focus predictable.
- [ ] Check 320 × 568 with timing controls expanded, 390 × 844, landscape, and large text.
      Long credits must remain readable without collapsing the scrollable lyric viewport or covering the player.
      Use the visual-design and browser-verification procedures at implementation time; retain the current visual language.
- [ ] Run `node --test tools/test-youtube.mjs`; record browser viewport measurements and screenshots separately from Node behavior assertions.

## Task 4: Guard releases and verify the increment

**Files:** Modify both Gradle files, CI, and project guidance from the ownership table.
Create `docs/notes/2026-12-01-licensed-catalog-step-1-verification.md` only when checks are performed; use the actual execution date if later.

**Interfaces:** Gradle `verifyReleaseCatalog` fails while the only source is the sample implementation, with `Production catalog source is not configured; sample catalog cannot be released` and no lyric or credential output.

- [ ] Register the shared guard and connect it to every iOS Release framework link task and Android release build entry point, including `assembleRelease` and `bundleRelease`.
      Use actual registered task identities, not substring inspection of the requested command line.
      Ensure the Xcode Release framework path reaches the same guard and Debug builds remain available.
- [ ] Verify guard failure before trusting it: invoke the guard directly and through Android assemble/bundle and iOS simulator Release framework tasks.
      Capture the expected diagnostic, not merely any nonzero exit; missing SDKs or signing failures do not prove this guard.
      Repeat the entry-point check after a successful Debug build to exclude stale generated sample output bypassing it.
      Invoke Archive for the actual SingBridge distribution scheme on generic iOS and require the intended guard diagnostic.
      If environment or signing prevents this, record framework-only evidence and mark the app Archive distribution path unverified.
- [ ] Add bounded CI assertions for the guard on Linux and macOS, running before heavy build steps.
      Keep existing server and evaluation checks until step 2 removes their owners; do not upgrade dependencies or actions.
- [ ] Update `AGENTS.md`, `CLAUDE.md`, and `README.md` to distinguish the usable sample catalog from pending production source, subscription, counts, legacy-code deletion, and saved-data migration.
      Document the metadata/source contract, sample provenance, credits entry points, and intentional Release failure.
      Do not claim the complete licensed-catalog acceptance criteria or close #120.
- [ ] Run `node --test tools/test-youtube.mjs server/pronunciation.test.mjs` and `./gradlew :shared:jvmTest`.
- [ ] After resource and SDK checks, run `./gradlew :androidApp:assembleDebug :androidApp:lintDebug`, then `./gradlew :shared:linkDebugFrameworkIosSimulatorArm64`, then generate and build the iOS host using the exact commands in `README.md`.
- [ ] On Android and iOS, verify catalog selection, both lyric modes, seeking, repeat, hiding lyrics, background pause, empty source, video failure, credits navigation, and unchanged local audio import/playback.
      Seed the old saved-library key and a personal audio/LRC import together in the same previous-version fixture.
      The catalog page must not read, write, or delete the old practice key, and the imported song must still play in 내 노래 after the update.
      Deletion of that fixture is a step 2 acceptance item, not a step 1 success claim.
- [ ] Run `trunk check --no-fix` with the changed paths explicitly listed and `git diff --check`.
      Before any authorized commit, also run scoped `trunk fmt`, inspect formatter changes, and rerun the relevant checks.
- [ ] Request an independent diff review focused on source boundaries, native lifecycle, release entry points, and retained playback behavior, then resolve findings and record observed evidence.
      Root retains staging, commit, and final verification ownership; no external posting follows without authorization.

## Completion and follow-up

Step 1 is complete when the sample catalog and credits work on both platforms, search is absent from the active implementation, no sample lyric enters a persistence or AI path, and real Release entry points reject the sample-only build.
Report any native or live-video check that could not run as unverified.
Then propose step 2: remove dormant AI/save/share code, clear earlier stored practices at the existing origin, and provide the specified old-share-code termination behavior.
Rights-correspondence updates and stale issue wording are separate follow-ups; do not silently include them in this implementation.

## Execution record — 2026-12-02

The implementation and focused review corrections are present in the working tree.
See [verification evidence and remaining acceptance](../notes/2026-12-02-licensed-catalog-step-1-verification.md) for observed checks and limits.
The original demo upload, complete native playback acceptance, and previous-release upgrade acceptance remain pending.
No commit or external publication was authorized or performed.

### Follow-up — 2026-12-02

Baseline-to-current upgrade checks now pass on Android and iOS for the synthetic old-practice and native audio/LRC fixture.
The verification record describes the actual readers, installed builds, and remaining limits.
The original demo was reviewed locally; upload and live YouTube acceptance remain deferred.

### Original video connection follow-up — 2026-12-02

The operator confirmed the original demonstration upload and its not-made-for-kids setting.
Both display modes now use that video, with no change to the original timeline.
Android first-lyric-touch playback, full-song repeat, and background pause without automatic foreground resume now have live player evidence.
See the verification record for the remaining iOS and provider-setting acceptance limits.
Commit and external publication remain unauthorized.

### PR publication authorization — 2026-12-02

The operator requested publication through the PR workflow after the local verification report.
Scoped commits, branch push, PR creation, and review responses are authorized for this increment.
The announced scope leaves merge to the operator and keeps the documented native verification limits visible.

### Pre-publication corrections — 2026-12-02

Full candidate review added an Xcode Archive guard that also rejects a Debug configuration, with the corresponding CI rejection check.
Catalog JSON is escaped before insertion and inserted after the static fragments so source text cannot alter HTML or become a template placeholder.
Player failures now terminate the lyric loading message, and the README identifies the retained server as disconnected.
The verification record separates the regression fixtures and existing native observations from pending final-candidate build checks.
