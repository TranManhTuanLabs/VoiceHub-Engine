# ai-explore — VoiceHub

Trial round 2026-12-26. One commit per idea; nothing merges to main until Manh picks it.

## 1. VoiceHub README header
- Idea: replace upstream NekoSpeak README header with VoiceHub name, description, badges and download link; upstream docs kept below with credit.
- Why: repo still presented itself as NekoSpeak v1.5.9 with upstream download links.
- Commit: bf9c7a7
- Test: open repo README on branch ai-explore; header says VoiceHub – TTS Engine, badges/download point to this repo, NekoSpeak credit present.
- CI: docs-only, no run; covered by run #13 below.

## 2. VieNeu error uses VoiceHub name
- Idea: error text "Open VoiceHub Engine" -> "Open VoiceHub".
- Why: app display name is VoiceHub.
- Commit: efd15fc
- Test: install VoiceHub-13.apk, pick VieNeu voice before downloading its model; error names VoiceHub.
- CI: Android contracts #13 green, pre-release v0.1.0-13, VoiceHub-13.apk.
