# SingBridge

A Kotlin Multiplatform song-practice app with local audio practice and a sample catalog prepared for licensed YouTube practice.

Project ID: `sing_bridge`.
Account scope: personal.

## Current experience

- One original Japanese practice verse with manually authored Hangul pronunciation.
- A bundled 28-second instrumental timing guide with a two-second count-in.
- Real Android Media3 and iOS AVPlayer playback.
- Playback position, seeking, current-line highlighting, selected-line repeat, and lyric hiding.
- Playback pauses when the app leaves the foreground.
- Import an audio file and UTF-8 LRC through the system document picker.
- Restore the last imported song after relaunch from an app-private copy.
- Browse two display modes of one original spoken demonstration in **노래 찾기**.
- View catalog credits from the app information area.
- Catalog practice uses the official embedded player for the confirmed original demo.

The bundled local audio is an instrumental timing guide without vocals.
The separate catalog demo uses synthesized Japanese speech to match the original example sentences and timestamps.
Both catalog entries use the same uploaded original demo with its matching timeline.
An entry without a video shows **데모 영상 준비 중**, and no unrelated video is substituted.
The local practice and audio/LRC import flow remain unchanged.

## Catalog playback and lyrics

The app opens on **노래 찾기**.
The **파일 연습** and **내 노래** tabs retain local practice and audio/LRC importing.
The catalog follows the [licensed song catalog spec](docs/specs/2026-12-01-licensed-catalog.md) and uses the original sample source.
There is no YouTube search, arbitrary video link entry, LRCLIB search, pronunciation generation, save, or share action on the catalog page.

Catalog metadata and lyrics are separate in `YouTubeCatalog.kt`.
`catalogLyricSource.load(songId, signal)` returns one song's timed lines or null, without disk storage.
The original-only response omits Hangul fields.
The source validates its limits and the page validates the returned song identity before rendering text nodes.
Licensed content and its delivery format are not implemented; real lyric data belongs in a separate private repository after contractual review.

For playable entries, selecting a song opens the visible official player without autoplay.
Tap a lyric line to seek to its timestamp plus the session offset and begin playback.
The timing controls retain the ±600-second limit, repeat, scrolling, and lyric hiding.
Returning to the catalog destroys the practice session; late lyric responses, player callbacks, and timeouts cannot reopen it or affect the next song.
A video failure stops that practice without restoring or substituting another video.
An empty or failed lyric source still allows video playback.
Switching native tabs or backgrounding pauses playback; returning does not autoplay.

Song credits appear next to the lyrics, with a full credits view reachable from practice and the discovery information area.
Opening credits pauses playback and returning preserves the current session offset without autoplay.

When the catalog page loads, it removes the former saved practices and pronunciation-language preference from the existing WebView origin.
Under **노래 찾기 → 이전 공유 코드**, entering a former sharing message shows that sharing has ended without opening the video or requesting lyrics.
Personal audio/LRC imports use separate native storage and are unaffected.

### Store sandbox

The [subscription spec](docs/specs/2026-12-03-catalog-subscription.md) owns pricing and restore acceptance.
RevenueCat KMP uses an anonymous App User ID and checks the `catalog_lyrics` entitlement for the current platform's store.
Configure one monthly package in the current offering, attach each platform's product to that entitlement, and use an auto-renewing Play base plan.
Use RevenueCat's default **Transfer to new App User ID** restore behavior and keep App Store Family Sharing and introductory offers disabled for this product.
Debug builds with an unset SDK key open the original sample preview without billing.
With billing enabled, **구매 복원** is available from the song list even when YouTube is unavailable.

`.env.example` lists every key that this section and the next one use.
To enable store sandbox billing on Android, set `SINGBRIDGE_REVENUECAT_ANDROID_PUBLIC_KEY` as a Gradle property or an environment variable.
On iOS, pass `SINGBRIDGE_REVENUECAT_IOS_PUBLIC_KEY` as an Xcode build setting.
Supply the platform's public RevenueCat SDK key when building.
Use an App Store sandbox tester or a Play license tester with the store product available.
Verify purchase and cancellation, then restore from a fresh install using the same store account and a separate install using a different account.

### Display counts

The [display counts spec](docs/specs/2026-12-04-catalog-display-counts.md) owns per-song lyric display reporting.
PostHog native Android and iOS SDKs capture only `catalog_lyric_displayed` with `display_id`, `song_id`, `display_mode`, and `platform`, with automatic capture disabled and total app MAU kept separate in App Store Connect and Google Play Console.
The app removes the properties that the SDKs add and disables location lookup.
Enable **Discard client IP data** in the PostHog project settings, because the app cannot stop the server from storing the request's IP address.
Sample-preview builds and automated tests do not send events to production PostHog.

To enable non-production PostHog verification alongside store sandbox billing, set `SINGBRIDGE_POSTHOG_ANDROID_PROJECT_TOKEN` as a Gradle property or an environment variable on Android, or the Xcode build setting `SINGBRIDGE_POSTHOG_IOS_PROJECT_TOKEN` on iOS.
Override `SINGBRIDGE_POSTHOG_HOST` the same way on each platform if the project uses a host other than `https://us.i.posthog.com`.

### Original local demo

On macOS with the Kyoko system voice and FFmpeg installed:

```bash
python3 tools/generate_catalog_demo.py
```

The generator reads the exact catalog timeline, produces speech at 2, 8, 14, and 20 seconds, and writes a 28-second `build/catalog-demo/catalog-demo.mp4` with matching SRT/VTT captions.
The silent tail starts at 26 seconds.
The video is an original spoken timing demonstration, not a commercial song or a vocal performance.
The operator uploaded the original demo and confirmed that it is not made for kids.
See the [verification record](docs/notes/2026-12-02-licensed-catalog-step-1-verification.md) for its source URL and observed native playback results.
Deterministic player fixtures and local-media checks alone do not establish live YouTube or native phrase-seek acceptance.

### Release gate

All store release entry points intentionally fail with:

```log
Production catalog source is not configured; sample catalog cannot be released
```

The guard covers Android release builds, iOS Release frameworks, and host Archive builds even when Debug is selected.
A private file or build flag cannot enable the sample-only release.
Production delivery, store sandbox verification, and non-production PostHog verification remain release requirements.

Verify actual entry points, distinguishing the intended rejection from SDK or signing errors:

```bash
bash tools/verify-catalog-release.sh ./gradlew :androidApp:assembleRelease
bash tools/verify-catalog-release.sh ./gradlew :androidApp:bundleRelease
bash tools/verify-catalog-release.sh ./gradlew :shared:linkReleaseFrameworkIosSimulatorArm64
bash tools/verify-catalog-release.sh xcodebuild -project iosApp/SingBridge.xcodeproj -scheme SingBridge -configuration Release -destination 'generic/platform=iOS' -archivePath build/catalog-guard.xcarchive -derivedDataPath build/ios CODE_SIGNING_ALLOWED=NO archive
bash tools/verify-catalog-release.sh xcodebuild -project iosApp/SingBridge.xcodeproj -scheme SingBridge -configuration Debug -destination 'generic/platform=iOS' -archivePath build/catalog-debug-guard.xcarchive -derivedDataPath build/ios CODE_SIGNING_ALLOWED=NO archive
```

The Archive check uses the distribution scheme with signing disabled to test the build boundary; it is not a signed distribution or a store submission.

## Import a song

Choose the **내 노래** bottom tab, select an audio file, then select the matching LRC.
Successful importing returns to **파일 연습** without autoplay.
Audio must be decodable by the native platform and at most 256 MiB; LRC must be UTF-8 and at most 1 MiB.
The app copies audio into private storage and uses its measured duration.
The original files are not modified, and broad storage permissions are not requested.
Cloud file providers may need to download a selected file first.
The Files/document picker is supported; Apple Music library and DRM-protected media are not import sources.

Supported LRC includes minute/second timestamps with optional two- or three-digit fractions, repeated timestamps, and common metadata.
Simultaneous lines are combined; empty timestamped lines end the preceding lyric.
Nonzero offsets, word-level enhanced LRC, malformed timestamps, and out-of-range lyrics are rejected with an explanation.
Imported lyrics display original text only; pronunciation is not generated.
The saved format contains source LRC rather than pronunciation layers, leaving future derivation independent of this storage version.

Cancellation, invalid lyrics, and a failed manifest write keep the previous song.
**샘플곡으로** clears the saved import and returns to the bundled verse.
See `docs/specs/2026-09-27-local-import.md` for the supported subset and limits.

## Structure

```plaintext
androidApp/                  Android application host
shared/src/commonMain/       Shared Compose UI and practice behavior
shared/src/commonTest/       Behavior tests using a controlled playback adapter
shared/src/androidMain/      Media3 playback adapter
shared/src/iosMain/          AVPlayer adapter and Compose view controller
iosApp/project.yml          Source configuration for XcodeGen
iosApp/SingBridge/           SwiftUI application host
tools/generate_sample.py     Reproducible sample-audio source
docs/specs/                  Agreed baseline scope
docs/plans/                  Execution plan
docs/notes/                  Verification evidence
```

## Prerequisites

Use JDK 17 (the CI version), Android SDK 36, and Android Build Tools 36.0.0.
The Gradle version and distribution checksum are pinned in the [wrapper properties](gradle/wrapper/gradle-wrapper.properties).
For iOS, use macOS with Xcode, an installed iOS simulator runtime, and XcodeGen.
The deployment targets are Android API 26 or later and iOS 17.2 or later.
Simulator builds target Apple Silicon.
The JVM target exists for tests only.

Set `JAVA_HOME` to your JDK before invoking Gradle or Xcode.
On a Mac with Android Studio installed, its bundled runtime can be used:

```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
```

Set the Android SDK path in the ignored `local.properties` file:

```properties
sdk.dir=/absolute/path/to/Android/sdk
```

## Android

Open this directory in Android Studio, sync Gradle, and run `androidApp` on an emulator.
To build and check from a terminal:

```bash
./gradlew :shared:jvmTest :androidApp:assembleDebug :androidApp:lintDebug
```

The debug APK is `androidApp/build/outputs/apk/debug/androidApp-debug.apk`.
Use an explicit emulator ID to install it:

```bash
adb -s emulator-5554 install -r androidApp/build/outputs/apk/debug/androidApp-debug.apk
adb -s emulator-5554 shell am start -n kr.donminzzi.singbridge/io.github.andrewdongminyoo.singbridge.MainActivity
```

## iOS

Generate the Xcode project from its source configuration:

```bash
xcodegen generate --spec iosApp/project.yml
```

Open `iosApp/SingBridge.xcodeproj`, choose the SingBridge scheme and an iOS simulator, then run.
The Xcode build phase compiles and embeds the shared Kotlin framework and Compose resources.
The generated Xcode project is ignored and should not be edited directly.
Physical-device signing requires your own development team configuration.

To check a simulator build without device signing:

```bash
xcodebuild -project iosApp/SingBridge.xcodeproj -scheme SingBridge \
  -configuration Debug -sdk iphonesimulator \
  -destination 'generic/platform=iOS Simulator' \
  -derivedDataPath build/ios ARCHS=arm64 CODE_SIGNING_ALLOWED=NO build
```

## Dependencies

Versions are pinned in `gradle/libs.versions.toml` and the Gradle wrapper.
Compose supplies the shared UI and resources.
Media3 supplies Android playback and audio-focus handling.
Coroutines poll actual playback position for lyric highlighting.
AVPlayer is supplied by iOS.
RevenueCat KMP handles subscription billing on Android and iOS.
AndroidX WebKit limits billing messages to the catalog document's origin.

When changing dependencies, resolve the tested configurations and regenerate their lockfiles:

```bash
./gradlew :shared:jvmTest :androidApp:assembleDebug :androidApp:lintDebug \
  :androidApp:assembleDebugAndroidTest \
  :shared:linkDebugFrameworkIosSimulatorArm64 --write-locks
```

AGP 9.1.1 UTP host-tool constraints are scoped to the exact internal configurations in `androidApp/build.gradle.kts`.
They update Guava JRE, Netty, Bouncy Castle, HttpClient and Commons Lang without replacing the app's Guava Android variant.
These internal names are not a stable AGP API; recheck the constraint allowlist and lock guard on every AGP update.
The AndroidX runner and JUnit extension are pinned test-only dependencies for the instrumentation smoke test.
Resolve all Android configurations with `:androidApp:dependencies --write-locks` after updating UTP constraints, then run:

```bash
python3 -B -m unittest discover -s tools -p test_verify_utp_security.py
python3 -B tools/verify_utp_security.py
```

Run native build jobs sequentially on memory-constrained machines.

## Hosted Linux setup

`setup.sh` prepares Android SDK 36 and Build Tools 36.0.0 in a Linux x86_64 container with an existing JDK from version 17 through 25.
It reuses a configured Android SDK when possible and otherwise downloads checksum-pinned Android command-line tools.
The download path requires `curl`, `unzip`, and `sha256sum`; the script reports any missing prerequisite by name.
SDK environment overrides are normalized with GNU Coreutils `realpath`, including paths that do not exist yet.
The default local SDK directory and generated environment file are ignored by Git.
iOS builds require macOS and are not part of Linux setup.

```bash
bash ./setup.sh
source ./.singbridge-env
./gradlew :shared:jvmTest :androidApp:assembleDebug :androidApp:lintDebug
```

For Codex hosted environments, use `bash ./setup.sh` as the repository setup command.
The setup shell does not export variables into later agent shells; source `.singbridge-env` before running Gradle in those shells.
Linux ARM64 is not supported by this Android setup script.

## Continuous integration and quality checks

`.github/workflows/ci.yml` defines checks for pull requests, pushes to `main`, and manual runs.
The workflow checks shared behavior and Android builds on Linux, builds the unsigned iOS simulator host on macOS, and runs Trunk separately.
The Linux Android job also boots an isolated API 36 x86_64 emulator and executes `:androidApp:connectedDebugAndroidTest` through the UTP security guard.
`UtpSmokeTest` reads the installed package, launch-intent metadata and resources without starting an activity or contacting a provider.
The guard requires a passing, nonzero JUnit result and observes `EmulatorControlPlugin` in the serialized runner configuration during execution.
The emulator uses JWT-protected gRPC with matching discovery and allowlist metadata; missing authentication, a skipped test and `NO-SOURCE` fail this check.
Only a sanitized JUnit summary and boolean/count security metadata are uploaded; raw UTP protobufs, emulator authentication files and emulator logs stay private to the ephemeral runner.
GitHub Actions execution is distinct from the local checks recorded in `docs/notes/2026-09-27-automation.md`.

Trunk runs the linters pinned in `.trunk/trunk.yaml`, covering formatting, spelling (`cspell.config.yaml`), workflow syntax and action pins, shell scripts, Markdown, YAML, Python, TOML, Kotlin, and secret and dependency scanning.
Ktlint uses managed Java, the Android Studio code style, Compose-aware function naming, and trailing commas from `.editorconfig`.
A SARIF lint command supplements the pinned plugin formatter so non-fixable rules also fail the gate.
Gradle remains responsible for Kotlin compilation and Android lint.
The generated Gradle wrapper is excluded only from ShellCheck and shfmt.

```bash
trunk check --no-fix
```

The pre-push Trunk check is enabled.
Automatic pre-commit formatting is enabled.
Use `trunk actions list` to inspect local hook installation.

## Sample provenance

The short practice verse, Hangul pronunciation, melody, and waveform generator were authored for this project.
No commercial lyric service, copyrighted recording, downloaded audio, or synthesized third-party voice is bundled.
To regenerate the audio after editing its source:

```bash
python3 tools/generate_sample.py
```

The player reports actual media time.
The UI does not advance an independent simulation clock.
Line intervals are start-inclusive and end-exclusive, so the count-in and ending have no active lyric.
Automatic pronunciation generation requires language-specific reading rules and human review before expansion.

## Project guidance

`AGENTS.md`, this README, and `docs/{notes,plans,specs}` provide the initial repository baseline.
For future repository setup, `/init` can review agent guidance.
Trunk configuration lives in `.trunk/`.

See `docs/notes/2026-09-27-verification.md` for checks actually performed and remaining limits.
See [YouTube player verification](docs/notes/2026-09-27-youtube-player-verification.md) for the embedded-player checks and runtime limits.

## License

Copyright (c) 2026 Dongmin Yu. All rights reserved.
The source is public for reference only and is not open source.
Using, copying, modifying, or redistributing it requires written permission from the copyright holder; see [`LICENSE`](LICENSE).
