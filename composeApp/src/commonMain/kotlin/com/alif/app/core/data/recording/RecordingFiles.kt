package com.alif.app.core.data.recording

import okio.Path

/**
 * Beta recordings waiting for upload: `<root>/<uid>/<name>.wav`. The same name is used in Storage,
 * `recordings/{uid}/{letterId}_{mode}_{result}_{attemptId}.wav`, so the file name alone says what it is.
 */
class RecordingFiles(val root: Path) {
    fun folder(uid: String): Path = root / uid

    fun file(uid: String, letterId: String, mode: String, result: String, attemptId: String): Path =
        folder(uid) / "${letterId}_${mode}_${result}_$attemptId$EXTENSION"

    fun storagePath(uid: String, file: Path): String = "$STORAGE_FOLDER/$uid/${file.name}"

    fun isRecording(file: Path): Boolean = file.name.endsWith(EXTENSION)

    private companion object {
        const val EXTENSION = ".wav"
        const val STORAGE_FOLDER = "recordings"
    }
}
