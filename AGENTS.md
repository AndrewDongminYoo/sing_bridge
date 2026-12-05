# SingBridge

## Project identity

- Project ID: `sing_bridge`
- Account: personal (`AndrewDongminYoo`)
- Product name: SingBridge
- Runtime: Kotlin Multiplatform with Compose Multiplatform for Android and iOS.

## Scope

Build the licensed catalog foundation with original demonstration content, following `docs/specs/2026-12-01-licensed-catalog.md`.
Keep the official YouTube player visible; catalog lyrics are fetched one song at a time through the page source interface.
Keep licensed content out of this public repository; decide actual delivery only after final contract review.
Use only the confirmed original demo for its matching timeline; never substitute another video.
Release builds must fail while only the sample source exists.
Subscription access follows `docs/specs/2026-12-03-catalog-subscription.md` and display counts follow `docs/specs/2026-12-04-catalog-display-counts.md`; store sandbox and non-production PostHog verification remain before release.
Clear the retired WebView practice and pronunciation preference keys at the existing app origin without reading them.
Keep the retired pronunciation server and saved-practice and sharing paths out of the app.
Never embed OpenAI credentials or send catalog lyrics to any AI service.
Treat catalog fields as text and preserve request limits, cancellation, and player-session callback checks.
Keep local AudioPlayer practice and personal audio/LRC imports unchanged.
The local sample audio is an instrumental timing guide; the catalog demo is original synthesized speech.

## Workflow

Use this main workspace.
Keep native builds sequential.
Store specs in `docs/specs`, plans in `docs/plans`, and evidence in `docs/notes`.
Keep dependency versions pinned and regenerate Gradle lockfiles when dependencies change.
Change `iosApp/project.yml` before regenerating the Xcode project with XcodeGen.
Change `tools/generate_sample.py` before regenerating local sample audio.
Change the timeline in `YouTubeCatalog.kt` or `tools/generate_catalog_demo.py` before regenerating the catalog demo.
Change `tools/generate_app_icon.py` before regenerating the Android and iOS app icons.
Do not commit generated build output or machine-specific SDK paths.
For hosted Linux x86_64 containers, run `bash ./setup.sh` and source `.singbridge-env` before invoking Gradle in a later shell.
Keep `.singbridge-env` and `.android-sdk/` out of Git.
Use `trunk check --no-fix` for routine quality checks.
Trunk pre-commit formatting is enabled; stage with `git add` and commit the index, and review what the formatter rewrote before pushing.

## Checks

- Shared behavior: `./gradlew :shared:jvmTest`
- Shared YouTube page behavior: `node --test tools/test-youtube.mjs tools/test-release-guard.mjs` (Node 22 or later).
- LRCLIB coverage tool: `node --test tools/lyrics-coverage/coverage.test.mjs` (no network).
- Android: `./gradlew :androidApp:assembleDebug :androidApp:lintDebug`
- iOS framework: `./gradlew :shared:linkDebugFrameworkIosSimulatorArm64`
- iOS host: generate with `xcodegen generate --spec iosApp/project.yml`, then use the simulator build command in `README.md`.
- Native runtime: confirm playback, seeking, repeat, hiding lyrics, and background pause on a simulator or emulator.
- Automation: validate `.github/workflows/ci.yml` with actionlint through Trunk and `setup.sh` with `/bin/bash -n setup.sh` plus ShellCheck.
- Hosted setup: distinguish controlled fixture tests from real Linux installation and GitHub-hosted execution.
