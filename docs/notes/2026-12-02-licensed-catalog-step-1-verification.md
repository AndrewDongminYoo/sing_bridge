# Licensed catalog step 1 verification

Date: 2026-12-02 (KST).
Scope: [approved implementation plan](../plans/licensed-catalog-step-1.md), based on `8019cc1`.
This is local implementation evidence, not complete licensed-catalog acceptance or approval to distribute.

## Implemented boundary

The active catalog page separates metadata from an asynchronous lyric source, shows original-only and manually authored Hangul modes, and provides song and catalog credits.
The two entries describe one original spoken demonstration.
Both entries now use the operator-confirmed original demonstration video `hfqzfWWCTTQ`.
Selecting an unavailable entry explains that the demo is being prepared and never substitutes another video.

The page no longer loads YouTube search, LRCLIB, pronunciation, saved-practice, or sharing scripts or native bridges.
Dormant implementations remain for delivery step 2.
Local practice and native audio/LRC import code were not changed.
Production release entry points reject the sample-only catalog.

## Automated and build checks

| Check                                                                                           | Observed result                                          |
| ----------------------------------------------------------------------------------------------- | -------------------------------------------------------- |
| `node --test tools/test-youtube.mjs tools/test-release-guard.mjs server/pronunciation.test.mjs` | 54 passed, zero failed or skipped                        |
| `./gradlew :shared:jvmTest`                                                                     | Passed; includes the actual assembled HTML reader        |
| `./gradlew :androidApp:assembleDebug :androidApp:lintDebug`                                     | Passed after the review fixes                            |
| `./gradlew :shared:linkDebugFrameworkIosSimulatorArm64`                                         | Passed after the review fixes                            |
| XcodeGen and the README's unsigned Debug simulator host build                                   | Passed; final host build repeated after the review fixes |
| Scoped `trunk fmt`, then `trunk check --no-fix`                                                 | Passed; generated output was not staged                  |
| `git diff --check`                                                                              | Passed                                                   |

The JavaScript tests exercise source validation, data limits, cancellation, stale responses, stale player callbacks, readiness and lyric timeouts, display mode filtering, literal text rendering, seek/offset behavior, blank rows, drag protection, pause behavior, and credits navigation.
The active page fixture records storage and transport access; it observes no old-practice storage operations or pronunciation/share requests.
These fixture results do not establish actual YouTube playback.

## Release rejection

The shared guard, Android `assembleRelease` and `bundleRelease`, and iOS simulator Release framework link each emitted the intended missing-production-catalog diagnostic.
Android checks were repeated after a successful Debug build.
The actual SingBridge scheme's unsigned generic-iOS Archive failed with that same diagnostic, rather than a signing or SDK error.

An independent review found that excluding only the shared guard task could bypass its dependency.
The corrected Android artifact tasks and iOS Release link tasks now reject directly and cannot reuse an up-to-date artifact.
Android assemble, Android bundle, and iOS Release link were each invoked with `-x :shared:verifyReleaseCatalog`; all three still reached the intended rejection.
The verifier's own fixture rejects successful commands and unrelated build failures.

## Rendered checks

The local browser fixture uses the shipped page and original local media with a replacement player adapter.
It does not contact YouTube or establish embedding, regional availability, or made-for-kids status.
The following measurements used expanded timing controls and long credit text.

| Viewport and text         | Player        | Lyric viewport | Credit region |
| ------------------------- | ------------- | -------------- | ------------- |
| 320 × 568, 16px root text | 296 × 200px   | 296 × 104px    | 147.4 × 18px  |
| 390 × 844, 16px root text | 366 × 253.2px | 366 × 232.8px  | 217.4 × 18px  |
| 844 × 390, 16px root text | 406 × 274px   | 406 × 104px    | 257.4 × 18px  |
| 320 × 568, 48px root text | 296 × 200px   | 296 × 312px    | 296 × 54px    |

At 48px, the page scrolls vertically so the player and lyric minimum sizes remain usable and the controls stay reachable.
The full credit view exposes the complete credit text.
An independent WebKit touch fixture reproduced the 48px measurements and verified return focus to the invoking catalog or practice button.
It also verified that turning repeat off before readiness leaves both the checkbox and player repeat state off.

The review initially reported four defects: repeat state during readiness, touch focus return, zero-width credits at large text, and excluded release guards.
All four were corrected and the focused independent recheck returned CLEAR / APPROVE.

## Native Android evidence

The existing test AVD displayed the two unavailable catalog entries and both full credit entries.
At the app's existing HTTPS origin, a valid version-1 old-practice fixture was seeded alongside an existing native audio/LRC fixture.
After allowing the WebView storage write to flush, installing the latest Debug APK over the existing app, and launching a new process, the old key's exact JSON value remained present.
The imported song restored with its original lyric rows and advanced from 0:00 to 0:01 during native playback.

The initial check demonstrated fixture preservation across a Debug installation and fresh process.
It was not a complete previous-release upgrade test: the immediately preceding installed build was an earlier build of this increment.
The follow-up below supersedes that limitation for the specified fixture.
The first seed attempt was force-stopped before it persisted; that attempt is not counted as preservation evidence.
The test emulator was shut down after verification.

## Native iOS evidence

The latest unsigned Debug host was installed and launched on an iPhone 16 Pro simulator using iOS 26.5.
A captured screen showed both catalog entries, the credits entry point, and the three native tabs.
The simulator was shut down after the check and retains that Debug installation.
The initial native UI control tool could not find a Simulator window, so interactive iOS navigation was not counted as verified at that stage.

## Baseline-to-current update follow-up

The original demo was reviewed locally, and upload remained deferred.
An isolated source archive of `8019cc1` built successfully for Android Debug and the iOS Debug simulator host.
No source or credential file was copied from the modified workspace into that baseline.
The native tests used the existing test AVD and the iOS 26.5 test simulator sequentially.

A valid version-1 saved-practice fixture and a native audio/LRC fixture coexisted in each baseline installation.
The baseline page actually rendered the saved entry, and the native practice screen restored the imported song before the update.
On iOS, the saved entry was seeded through the real WKWebView's JavaScript localStorage API using a debugger expression; the shipped source was not instrumented or changed.
The native audio/LRC manifest and audio file were copied into the test app's private import directory.

Both apps were then updated by installing the latest Debug build over the baseline without uninstalling it.
After launch in a new process, the actual WebView localStorage reader returned the exact saved fixture at `https://io.github.andrewdongminyoo.singbridge` on both platforms.
The new catalog contained two entries, and the former arbitrary-video input was absent.
The iOS storage assertion was also checked against an invalid fixture and rejected it.
The imported song and lyric rows restored on both platforms, and actual native playback advanced the position.
The iOS current-line highlight also advanced during playback.

The iOS mirror provided a real simulator frame and working pointer input through `serve-sim` 0.1.49.
The current catalog credits screen opened and displayed both entries.
The in-app browser host was unavailable, so the same loopback preview was exercised in an isolated named browser session.
These observations replace the earlier iOS interaction limitation for this fixture and verify the planned baseline-to-current storage and import acceptance.
They do not cover every historical app version or arbitrary persisted data.

## Original demo and remaining acceptance

`python3 tools/generate_catalog_demo.py` generated the original 28-second spoken MP4 and matching SRT/VTT from the catalog timeline.
The generator rejects a spoken phrase that exceeds its allotted interval.
The local outputs remain under ignored `build/catalog-demo/`.
The operator subsequently confirmed the upload and that the video is not made for kids.
Both catalog entries now reference [the original demonstration](https://www.youtube.com/watch?v=hfqzfWWCTTQ).
The account setting was reported by the operator, not independently inspected in YouTube Studio.
The verification network's country is [UNKNOWN]; these checks do not establish worldwide availability.

### Live Android follow-up

The updated Debug APK was installed over the existing test AVD installation and launched in a fresh process.
Selecting the Hangul entry left the official player cued at zero without autoplay.
Before any tap on the official video controls, a native `adb` pointer tap on the first lyric started playback; the actual WebView player API reported state 1 at 3.68 seconds.
Android now allows the existing lyric touch handler to start media across the embedded player boundary.
The page retains `autoplay: 0`, foreground checks, and visible-player checks.
An autoplay-blocked callback exposes the official play action without discarding the lyrics, and stale callbacks remain ignored.

A 31-second sample of the real player's state observed the checked repeat option, playback at 27.70 seconds, a return to zero, and subsequent state-1 playback progressing beyond 1.92 seconds.
Sending the app to the launcher paused it at 21.248699 seconds.
Bringing the same activity to the foreground left it paused at exactly that position after 2.5 seconds.
WebView DOM actions also verified hidden lyrics, restoration, both complete credit entries, and original-only rows without Hangul.
Selecting the original-only entry again left the player cued at zero.
The emulator was shut down after verification and retains the updated Debug APK.

The focused independent review approved the video connection and first-touch correction with no blockers.
Its own Node run and the final root run both passed all 43 tests.
The final native Android observations above were performed separately from that review.

### Pre-publication review corrections

A full candidate review identified a Debug-configuration Archive path that did not reach the Release-only Kotlin guard.
The XcodeGen source now rejects `ACTION=install` and every non-Debug configuration before calling Gradle.
The actual source script was executed with controlled Xcode variables and a stub framework command: Debug Archive returned success before the correction and the intended rejection afterward; an ordinary Debug build remains permitted.
XcodeGen regenerated the host project with that guard, and CI now requires rejection from actual Debug and Release Archive invocations.
The new actual Archive invocations have not yet run locally; the earlier Release Archive evidence remains distinct from the script fixture.

The same review found that a script-closing tag in inline sample data could terminate its script element and that later template replacement could alter marker text inside that data.
The catalog now keeps its timeline as separate JSON, escapes it before HTML insertion, and enters the page after the static fragments.
Regression fixtures failed before the fixes and now preserve script-closing tags, HTML-comment syntax, quotes, line separators, template markers, and JavaScript replacement tokens as literal text.
Kotlin tests also exercise the actual catalog and full-page builders with hostile data.
The generator reads the relocated JSON; its timeline still produces exactly the existing uploaded-demo VTT.
No demo media was regenerated or uploaded for these corrections.

Player failure now replaces the lyric loading message with a terminal explanation.
The existing failure regression demonstrated the stale loading message before the fix and the terminal text afterward.
Independent focused rechecks approved these corrections, and the final Node run passed 46 tests.
After machine load recovered, the corrected candidate passed all 30 JVM tests, Android Debug assembly, and Android lint.
The iOS native build observations above precede these final corrections; current-candidate hosted build results must be read separately from the PR checks.

### Hosted review corrections

The first published head, `7b31728`, passed all hosted CI jobs, including the iOS simulator build and both Archive rejection checks.
The [run](https://github.com/AndrewDongminYoo/sing_bridge/actions/runs/46780082446) belongs to that head; later corrections require their own CI result.

Source validation now visits every lyric-array index, rejecting sparse input before any rows reach the renderer.
Equal timestamps form one seek and highlight group after source validation, while each original line keeps its own optional Hangul directly below it.
A long group is not reinterpreted as an oversized source row.
Standalone blank markers remain valid, and no row stays active at the playback endpoint.

Player failure resets the stopped clock.
API startup distinguishes pending connection from script failure or timeout and directs users to fully exit and restart the app after restoring connectivity.
The player retains inline controls and the same-channel related-video setting.
The documented [current-video URL reader](https://developers.google.com/youtube/iframe_api_reference#Retrieving_video_information) detects a different loaded video; the page then destroys the player, ends lyric practice, and clears the selected-song heading and credits.
The [related-video parameter](https://developers.google.com/youtube/player_parameters#rel) limits recommendations to the same channel but does not disable them.

Eight regression cases failed against the pre-correction source, and the updated Node suite passed all 54 tests.
Independent fixtures also reproduced the long-group validation and missing-Hangul pairing defects before their corrections.
Mutation checks on disposable source copies removed credits pausing and endpoint highlight clearing; the corresponding tests failed in both cases.
These controlled fixtures do not establish live recommendation navigation or iOS repeat/background playback.

### Remaining iOS live checks

An earlier iOS check observed playback starting from the first lyric touch with the existing media user-action setting.
Complete live repeat and foreground/background acceptance still needs a recorded follow-up.
That additional run was deferred after the Mac's one-minute load reached 114.56; an independent read-only recheck measured 108.82 against 10 CPU cores and found two competing Xcode build processes.
No Android emulator or iOS simulator remained booted at that point.
Retry after the one-minute load is at most 10 and competing heavy jobs have finished.

The following acceptance remains unverified:

- Complete live YouTube acceptance on iOS, beyond the earlier first-lyric-touch playback observation.
- Independent YouTube Studio kids-status and verification-network country evidence.
- Hosted Linux/macOS CI execution for the PR candidate.
- Production catalog delivery, licensed content, subscription, display counts, and step-2 migration or deletion.

At the end of local verification, no commit, push, PR, agent upload, or distribution had been performed.

### Follow-up on 2026-12-03

On `main` at `4d320c8`, all 69 tests passed with `node --test tools/test-youtube.mjs tools/test-release-guard.mjs server/pronunciation.test.mjs`.
XcodeGen and the unsigned iOS Debug simulator host build in the README also passed locally with Xcode 26.6.
The [CI run for `4d320c8`](https://github.com/AndrewDongminYoo/sing_bridge/actions/runs/47032732963) passed the iOS simulator host build, both iOS Archive rejection checks, and the JVM, Android build, and lint step.
The Android job was still running its emulator smoke test when checked.

The one-minute load rose from 7.22 before starting the dedicated iOS 26.5 simulator to 30.00 on a 10-core Mac during startup.
After the load returned to 8.89, a second boot raised it to 21.80 and reduced free swap to about 399 MiB.
A later retry on the currently registered iPhone 17 Pro simulator finished booting in 13 seconds, but the load reached 65.90 before the app was installed.
All three attempts ended with a simulator shutdown before installation of the new build.
The successful run below covers both behaviors.

### Completed iOS live verification

On a fourth boot, the iPhone 17 Pro simulator running iOS 26.5 stayed on while startup activity settled.
The one-minute load peaked at 130.27 in the sampled readings, fell to 50.45 two minutes after boot completed, and reached 12.19 during the run.
The previously built `4d320c8` Debug app was installed and opened through the catalog without a launch argument.

- The Hangul entry showed both scripts and the official YouTube player started from the first lyric tap. With repeat enabled, the player reached `0:28 / 0:28` and resumed playback at `0:03 / 0:28` without another tap.
- While the third phrase was playing, the Home button sent the app to the background. Returning after at least four seconds preserved the process and showed the same phrase without its playing highlight. The official controls showed a paused `0:19` in two captures taken at least three seconds apart.
- Next and previous phrase moved playback to `0:20` and `0:14`. Hiding lyrics left the video playing, and showing lyrics restored the lyric rows.
- The original-only entry played with Japanese lines alone. Both practice entries showed the current credit text, and the catalog credits screen showed both entries.

The local captures are under `build/verification/2026-12-03-ios-catalog-4d320c8/`.
The simulator was shut down after verification and retains the Debug build.
