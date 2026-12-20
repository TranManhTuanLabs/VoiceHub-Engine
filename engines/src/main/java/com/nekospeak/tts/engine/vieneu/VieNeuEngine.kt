package com.nekospeak.tts.engine.vieneu

import android.content.Context
import com.nekospeak.tts.data.EngineSettings
import com.nekospeak.tts.engine.OnnxSessions
import com.nekospeak.tts.engine.SynthesisRequest
import com.nekospeak.tts.engine.TtsAudioSink
import com.nekospeak.tts.engine.TtsEngine
import java.io.File

// VieNeu Nano adapter: ONNX model is downloaded in-app on demand, never bundled.
// Clone voice is planned for v1.1, so supportsVoiceCloning stays false in v1.
class VieNeuEngine(
    private val context: Context,
    private val settings: EngineSettings,
    private val sessions: OnnxSessions,
) : TtsEngine {
    private val modelFile = File(context.filesDir, "models/vieneu/nano.onnx")
    @Volatile private var ready = false

    override suspend fun initialize(): Boolean {
        if (!modelFile.isFile) return false
        // Validate the downloaded graph through the shared ONNX Runtime session pool.
        ready = runCatching { sessions.getOrCreateSession("vieneu_nano", modelFile, settings.cpuThreads) }.isSuccess
        return ready
    }

    override suspend fun synthesize(request: SynthesisRequest, sink: TtsAudioSink) {
        check(ready || initialize()) { "VieNeu model not downloaded yet. Open VoiceHub Engine and download VieNeu Nano first." }
        // Graph IO wiring (sea-g2p phonemizer + flow-matching decode) lands with the
        // verified Nano export; fail loudly instead of emitting wrong audio.
        throw IllegalStateException("VieNeu synthesis graph wiring pending verified Nano export")
    }

    override fun getSampleRate(): Int = 24000
    override fun getVoices(): List<String> = listOf("vieneu_default")
    override fun release() { sessions.releaseSession("vieneu_nano"); ready = false }
    override fun isInitialized(): Boolean = ready
}
