package com.alif.app.ml.download

import androidx.work.Data
import androidx.work.WorkInfo
import androidx.work.workDataOf
import com.alif.app.ml.model.DownloadStatus
import com.alif.app.ml.model.ModelFailure

/** The WorkManager keys for the model download and how WorkInfo maps to [DownloadStatus]. */
internal object ModelWork {
    const val NAME = "alif-model-download"
    const val KEY_REASON = "reason"
    private const val KEY_DONE = "bytesDone"
    private const val KEY_TOTAL = "bytesTotal"
    private const val KEY_VERIFYING = "verifying"
    private const val PERCENT = 100

    fun progressData(done: Long, total: Long): Data = workDataOf(KEY_DONE to done, KEY_TOTAL to total)

    fun verifyingData(): Data = workDataOf(KEY_VERIFYING to true)

    fun percentOf(done: Long, total: Long): Int = if (total > 0) (done * PERCENT / total).toInt() else 0

    fun WorkInfo?.toStatus(): DownloadStatus = when (this?.state) {
        null, WorkInfo.State.CANCELLED -> DownloadStatus.Idle
        WorkInfo.State.ENQUEUED, WorkInfo.State.BLOCKED -> DownloadStatus.Running(0L, 0L)
        WorkInfo.State.RUNNING -> progress.toRunningStatus()
        WorkInfo.State.SUCCEEDED -> DownloadStatus.Succeeded
        WorkInfo.State.FAILED -> DownloadStatus.Failed(outputData.failure())
    }

    private fun Data.toRunningStatus(): DownloadStatus =
        if (getBoolean(KEY_VERIFYING, false)) DownloadStatus.Verifying else DownloadStatus.Running(getLong(KEY_DONE, 0L), getLong(KEY_TOTAL, 0L))

    private fun Data.failure(): ModelFailure =
        ModelFailure.entries.firstOrNull { it.name == getString(KEY_REASON) } ?: ModelFailure.UNKNOWN
}
