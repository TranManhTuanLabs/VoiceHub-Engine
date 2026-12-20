package com.nekospeak.tts.data

// Catalog of external open-source TTS engines. Website build may offer direct
// APK download/install; PlayStore build only links out (Play policy).
data class ExternalEngine(val name: String, val license: String, val url: String, val note: String)

object ExternalEngineCatalog {
    val engines = listOf(
        ExternalEngine("RHVoice", "GPL-3.0", "https://github.com/RHVoice/RHVoice", "Formant voices, many languages"),
        ExternalEngine("HayaiTTS", "GPL-3.0", "https://github.com/HayaiApp/HayaiTTS", "sherpa-onnx voice catalog"),
        ExternalEngine("NekoSpeak", "MIT", "https://github.com/siva-sub/NekoSpeak", "Upstream of VoiceHub Engine"),
        ExternalEngine("sherpa-onnx TTS engine", "Apache-2.0", "https://github.com/k2-fsa/sherpa-onnx", "Reference engine APKs"),
    )
}
