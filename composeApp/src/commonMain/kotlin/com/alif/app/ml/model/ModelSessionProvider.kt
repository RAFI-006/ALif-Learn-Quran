package com.alif.app.ml.model

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * The one ONNX Runtime session for the whole app, created lazily from the Ready model path. A newer
 * model path closes the old session first. Its file counts as "in use", so cleanup never deletes it.
 */
class ModelSessionProvider(private val model: PhonemeModel) : ModelFilesInUse {
    private val lock = Mutex()
    private var openPath: String? = null

    suspend fun session(modelPath: String): PhonemeModel = lock.withLock {
        if (openPath != modelPath || !model.isLoaded) open(modelPath)
        model
    }

    override fun pathsInUse(): Set<String> = setOfNotNull(openPath)

    private suspend fun open(modelPath: String) {
        model.close()
        openPath = null
        model.load(modelPath)
        openPath = modelPath
    }
}
