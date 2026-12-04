package com.alif.app.ml.model

/**
 * The on-device ONNX model (alif_phoneme_int8.onnx).
 * Input "wav": float32 [samples] (16 kHz, prepared by AudioPreprocessor).
 * Output "probs": float32 [1, frames, vocab] softmax → returned here as [frames][vocab].
 * Platform implementations: androidMain (onnxruntime-android), iosMain (onnxruntime-objc — TODO).
 */
interface PhonemeModel {
    val isLoaded: Boolean
    suspend fun load(modelPath: String)
    suspend fun infer(wav: FloatArray): Array<FloatArray>
    fun close()
}
