package com.alif.app.core.data.content

import kotlinx.io.files.Path

/**
 * Debug switch: where a model copied onto the phone by hand lives (Android: `getExternalFilesDir("models")`).
 * Used only while `config/manifest` has no model URL. Downloads go to `ModelStore` instead.
 */
data class ModelFiles(val dir: String) {
    val model: Path get() = Path(dir, MODEL)

    companion object {
        const val MODEL = "alif_phoneme_int8.onnx"
        const val MODEL_META = "alif_model_meta.json"
        const val SCORER = "alif_letter_scorer.json"
    }
}
