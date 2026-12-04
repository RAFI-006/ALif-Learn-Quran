package com.alif.app.feature.chapter.domain

import com.alif.app.ml.model.ModelRepository
import com.alif.app.ml.model.ModelState

/**
 * Before a lesson opens: is the teacher's listening model on the phone? Runs the model's ready check,
 * which also starts the download on Wi-Fi when it is missing, so the setup screen opens already moving.
 */
class IsVoiceReadyUseCase(private val models: ModelRepository) {
    suspend operator fun invoke(): Boolean {
        models.ensureModel()
        return models.state.value is ModelState.Ready
    }
}
