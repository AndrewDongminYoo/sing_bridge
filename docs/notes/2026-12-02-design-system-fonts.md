# Design system fonts

The bundled fonts are unmodified variable-weight TTFs from the official [Google Fonts repository](https://github.com/google/fonts/tree/38f49ace70adb7c6cfa5953562eba3fd59a01cb7) at commit `38f49ace70adb7c6cfa5953562eba3fd59a01cb7`.
Compose Multiplatform 1.10.3 uses `Font` variation settings to select weights 400 and 700 for Noto Sans KR and only 700 for Noto Sans JP.

| Bundled file       | Source                     |      Bytes | SHA-256                                                            |
| ------------------ | -------------------------- | ---------: | ------------------------------------------------------------------ |
| `noto_sans_jp.ttf` | [Noto Sans JP]             |  9,589,900 | `c2f3b4d463500a2ddcd3849cded1fceeb9fd6d1c32e6cbecd568453ba50fc68f` |
| `noto_sans_kr.ttf` | [Noto Sans KR]             | 10,414,588 | `194018e6b2b293a7964f037b25c0249ce1418bc9ab3c971060a03aa57861e252` |
| `OFL.txt`          | [JP license], [KR license] |      4,388 | `1c05c68c34f9708415aada51f17e1b0092d2cea709bf4a94cd38114f9e73d7d9` |

Both upstream licenses are byte-for-byte identical, so one copy of the SIL Open Font License accompanies both fonts.
The two fonts add 20,004,488 bytes before packaging compression.

[Noto Sans JP]: https://raw.githubusercontent.com/google/fonts/38f49ace70adb7c6cfa5953562eba3fd59a01cb7/ofl/notosansjp/NotoSansJP%5Bwght%5D.ttf
[Noto Sans KR]: https://raw.githubusercontent.com/google/fonts/38f49ace70adb7c6cfa5953562eba3fd59a01cb7/ofl/notosanskr/NotoSansKR%5Bwght%5D.ttf
[JP license]: https://raw.githubusercontent.com/google/fonts/38f49ace70adb7c6cfa5953562eba3fd59a01cb7/ofl/notosansjp/OFL.txt
[KR license]: https://raw.githubusercontent.com/google/fonts/38f49ace70adb7c6cfa5953562eba3fd59a01cb7/ofl/notosanskr/OFL.txt
