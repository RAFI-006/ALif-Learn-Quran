package com.alif.app.ml

import com.alif.app.ml.model.PhonemeModel

/**
 * iOS ONNX Runtime — TODO (see docs/IOS_ONNX.md).
 * Recommended: add the `onnxruntime-objc` pod (or SPM package) to iosApp, then either
 *  (a) call it through Kotlin/Native cinterop (CocoaPods plugin), or
 *  (b) write a tiny Swift class implementing a Kotlin interface and inject it from Swift at startup.
 * Option (b) is usually simpler. Input "wav" float32 [samples] → output "probs" [1, frames, vocab].
 */
class IosOnnxPhonemeModel : PhonemeModel {
    override val isLoaded: Boolean = false
    override suspend fun load(modelPath: String) = TODO("iOS ONNX Runtime not wired yet — see docs/IOS_ONNX.md")
    override suspend fun infer(wav: FloatArray): Array<FloatArray> = TODO("iOS ONNX Runtime not wired yet")
    override fun close() = Unit
}
