package com.alif.app.feature.lesson.domain

import com.alif.app.ml.model.ModelRepository
import com.alif.app.ml.model.ModelState
import kotlinx.coroutines.flow.StateFlow

/** Noor's listening model as the lesson and the voice setup see it. */
class ObserveModelStateUseCase(private val models: ModelRepository) {
    operator fun invoke(): StateFlow<ModelState> = models.state

    /** True when the download continues after the learner leaves the app (Android foreground job). */
    val downloadsInBackground: Boolean get() = models.downloadsInBackground
}

/** Ready check + pre-checks, then download. Without [userConfirmedCellular] it only starts on Wi-Fi. */
class EnsureModelUseCase(private val models: ModelRepository) {
    suspend operator fun invoke(userConfirmedCellular: Boolean = false) = models.ensureModel(userConfirmedCellular)
}

class RetryModelDownloadUseCase(private val models: ModelRepository) {
    suspend operator fun invoke() = models.retry()
}

/** Pauses: the job stops, the `.part` stays, and the next retry resumes it. */
class CancelModelDownloadUseCase(private val models: ModelRepository) {
    operator fun invoke() = models.cancel()
}
