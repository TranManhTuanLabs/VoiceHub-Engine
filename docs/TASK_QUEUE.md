# VoiceHub Engine — Task Queue

Open items only. Session/repo for every item is named so another chat does
not apply it to the wrong project.

## Icon

- [ ] **Proper iconset (deferred)** — Session: SeeLess AI Speech chat,
  2026-12-20. Repo: `TranManhTuanLabs/VoiceHub-Engine`.
  The current launcher icon is a temporary front: the SeeLess-derived v2
  artwork approved by Manh on 2026-12-20, shipped as base64 text
  (`app/src/main/icon/voicehub-launcher-icon.png.b64`) and decoded into a
  generated drawable by the `decodeVoiceHubLauncherIcon` Gradle task,
  because the GitHub connector in this installation only pushes UTF-8
  files. Replace it in one round with a proper iconset: adaptive
  foreground/background (plus monochrome), legacy mipmap densities if
  minSdk ever drops below 26, Play Store 512px icon, and in-app usages.
  Remove the `.b64` file and the decode task in the same round.
  Verification: enlarged + true-size (48px) preview approved by Manh,
  launcher icon checked on a real phone.
