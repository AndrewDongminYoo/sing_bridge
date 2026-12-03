# Licensed catalog step 2 verification

This records the second delivery step of the [licensed catalog spec](../specs/2026-12-01-licensed-catalog.md), tracked in #120.

## Automated checks

- All 52 shared page and release-guard tests passed. The new cases first failed on the previous page, which neither removed the old keys nor handled old share messages.
- All 37 offline pronunciation tools tests passed, and the reference fixture reported no baseline mismatches after the validators moved out of the removed server.
- Shared JVM tests, Android Debug assembly and lint, the unsigned iOS Debug simulator build, and scoped Trunk checks passed.

## Android update

The baseline Debug APK at `8019cc1` ran on a dedicated API 36 emulator.
Its actual WebView stored a synthetic saved practice, the prior pronunciation preference, and an unrelated test value at the existing HTTPS app origin.
A fresh baseline process read all three values before the update.

The candidate APK was installed over the baseline.
A new WebView process at the same origin reported both retired keys missing and the unrelated value unchanged.
Submitting a valid version-1 shared code showed the ending notice and left the catalog open.
The native import manifest and audio matched the fixture byte for byte, and the file practice screen restored the two LRC lines and played the imported audio to `0:03`.

The Android emulator was shut down and the dedicated virtual device was removed after verification.

## iOS update

The baseline Debug app at `8019cc1` ran on a dedicated iPhone 17 Pro simulator with iOS 26.5.
A debugger expression seeded the three synthetic values through the real WKWebView at the existing HTTPS app origin.
A different baseline process read the same values before the update.

The candidate Debug build was installed over the baseline.
The replacement process read the same origin, verified that both retired keys were absent, and found the unrelated value intact.
Submitting the old code in the WebView showed the ending notice and stayed on the catalog.
The native import manifest and audio still matched the original fixture byte for byte.
The file practice tab restored both LRC lines and highlighted the second line while playback reached `0:03`.

The simulator was shut down and the dedicated test device was removed.
The tests used synthetic storage values and the bundled original practice audio.
Local snapshots and screenshots are in `build/verification/stage2-local.hPonZb/`.
