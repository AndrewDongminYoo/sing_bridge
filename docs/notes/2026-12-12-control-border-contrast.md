# Control border contrast

This records the app part of #126: outlined controls drew their only boundary in `border` (#D8E1D9), at 1.25:1 against the cream background and 1.34:1 against white surfaces, below the 3:1 that WCAG 1.4.11 asks for a component boundary.

## Change

A new `controlBorder` token (#7A8A81) draws the boundary of interactive controls; `border` stays for dividers, panels, and non-interactive cards.

| Surface behind the control | Hex     | `border` | `controlBorder` |
| -------------------------- | ------- | -------: | --------------: |
| `background`               | #FAF7EF |   1.25:1 |          3.39:1 |
| `surface`                  | #FFFFFF |   1.34:1 |          3.63:1 |
| `subtle`                   | #E9F0E9 |   1.15:1 |          3.13:1 |

Ratios use WCAG 2 relative luminance.

- Compose: outlined buttons in practice and import, unselected lyric cards, and the Material `outline` role use `controlBorder`. `outlineVariant`, the import card, the divider, the navigation bar line, and the disabled slider track keep `border`.
- Catalog page: buttons (including lyric rows and catalog cards), text inputs, and practice actions use `--color-control-border`. The practice controls divider, sync panel, lyrics panel, credits cards, and the pressed-state inset keep `--color-border`.

The Figma design system tokens are unchanged; the `color/secondary` on `color/notice` pair in #126 is also unchanged.

## Checks

- `node --test tools/test-youtube.mjs tools/test-release-guard.mjs`: 69 tests passed.
- `./gradlew :shared:jvmTest` could not run in the hosted container, because the network policy blocked the Google Maven repository and the Android SDK download. CI runs the JVM tests, the Android build and lint, and the iOS simulator build.
- Not checked on a device or simulator.
