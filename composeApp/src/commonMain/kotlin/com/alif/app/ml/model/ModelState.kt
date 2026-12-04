package com.alif.app.ml.model

/** Why the model isn't usable right now. Every reason can be retried. */
enum class ModelFailure { OFFLINE, STORAGE, CHECKSUM, NETWORK, CANCELLED, NOT_HOSTED, BROKEN_FILE, UNKNOWN }

/** Noor's listening model (ONNX + meta + scorer) on this phone. */
sealed interface ModelState {
    data object NotInstalled : ModelState

    /** On mobile data: the learner must agree to the download first. */
    data class NeedsConfirmation(val sizeBytes: Long, val onCellular: Boolean) : ModelState
    data class Downloading(val bytesDone: Long, val bytesTotal: Long) : ModelState

    /** Size and sha256 are being checked; nothing is used before this passes. */
    data object Verifying : ModelState

    /** All three files verified. `null` meta/scorer path = the copy bundled in the app. */
    data class Ready(val modelPath: String, val metaPath: String?, val scorerPath: String?) : ModelState
    data class Failed(val reason: ModelFailure, val canRetry: Boolean) : ModelState
}

/** Whole percent done, 0 while the size is unknown. */
val ModelState.Downloading.percent: Int get() = if (bytesTotal > 0) (bytesDone * FULL_PERCENT / bytesTotal).toInt() else 0

private const val FULL_PERCENT = 100

/** A download is under way (the repository must not start a second one). */
val ModelState.isBusy: Boolean get() = this is ModelState.Downloading || this is ModelState.Verifying
