package com.alif.app.ml

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import com.alif.app.ml.model.PhonemeModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.nio.FloatBuffer

/** Android: ONNX Runtime Mobile. Input "wav" float32 [samples] → output "probs" [1, frames, vocab]. */
class OnnxPhonemeModel : PhonemeModel {
    private val env: OrtEnvironment = OrtEnvironment.getEnvironment()
    private var session: OrtSession? = null

    override val isLoaded: Boolean get() = session != null

    override suspend fun load(modelPath: String) = withContext(Dispatchers.Default) {
        if (session == null) {
            val options = OrtSession.SessionOptions().apply { setIntraOpNumThreads(2) }
            session = env.createSession(modelPath, options)
        }
    }

    @Suppress("UNCHECKED_CAST")
    override suspend fun infer(wav: FloatArray): Array<FloatArray> = withContext(Dispatchers.Default) {
        val s = requireNotNull(session) { "Model not loaded" }
        OnnxTensor.createTensor(env, FloatBuffer.wrap(wav), longArrayOf(wav.size.toLong())).use { input ->
            s.run(mapOf("wav" to input)).use { out ->
                (out[0].value as Array<Array<FloatArray>>)[0]
            }
        }
    }

    override fun close() {
        session?.close(); session = null
    }
}
