package com.alif.app.core.data.content

import kotlinx.io.files.Path

/** Downloads [url] into [target]: verify, then swap in atomically, so a broken download never replaces a good file. */
fun interface FileDownloader {
    /** [sha256] = expected lowercase hex, or `null` to skip the check (still a placeholder). */
    suspend fun download(url: String, sha256: String?, target: Path, onProgress: (Float) -> Unit)
}
