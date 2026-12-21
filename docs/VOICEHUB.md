# VoiceHub Engine

Free, open-source Android TTS engine APK. Fork of NekoSpeak (MIT, see NOTICE).
Package: `com.tranmanhtuanlabs.voicehub`. App name: VoiceHub. Repo: VoiceHub-TTS-Engine.

## Builds
- `website` flavor: may offer direct download/install of external engine APKs.
- `playstore` flavor: links only (Play policy forbids installing other apps);
  model packs still download in-app.

## Engines
- Bundled catalog keeps permissive engines; Phonon/Reverb (CC BY-NC) and
  eSpeak-NG data (GPL) are excluded from VoiceHub release packaging/catalog.
- VieNeu Nano (Vietnamese, Apache-2.0 model): adapter in
  `engines/.../vieneu/VieNeuEngine.kt`, ONNX Runtime, model downloads in-app
  on demand (~280 MB), never bundled. Graph IO wiring waits for the verified
  Nano export + sea-g2p phonemizer; until then synthesis fails loudly.
- External engine catalog: `data/.../ExternalEngineCatalog.kt`.
- Voice cloning: v1.1, not v1. Play AI-voice policy needs consent gate +
  in-app reporting before clone ships.

## Version / updates
Settings shows version + based-on attribution + releases link for checking
new versions. Model versions are pinned in the catalog entry.

## Icon
Temporary launcher art: SeeLess-derived v2 (teal), approved 2026-12-20.
Stored as base64 text and decoded at build time; a proper iconset is
queued in `docs/TASK_QUEUE.md`.
