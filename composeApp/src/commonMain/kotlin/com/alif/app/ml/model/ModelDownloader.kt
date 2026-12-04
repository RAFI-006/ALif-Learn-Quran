package com.alif.app.ml.model

import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.readAvailable
import okio.BufferedSink
import okio.FileSystem
import okio.buffer
import okio.use

/** A download step that failed; [reason] is what the learner is told if every retry fails too. */
class ModelDownloadException(val reason: ModelFailure, message: String) : Exception(message)

/**
 * Fetches one file into `tmp/<file>.part`, resuming what is already there:
 * `Range: bytes=<partSize>-` → 206 appends, 200 (server ignored the range) truncates and starts again.
 * A `.part` left by another manifest version is deleted first. Cancelling keeps the `.part`.
 */
class ModelDownloader(
    private val http: HttpClient,
    private val fs: FileSystem,
    private val store: ModelStore,
) {
    /** [onBytes] gets the size of the `.part` so far, after every chunk written. */
    suspend fun fetch(file: ModelFile, onBytes: suspend (Long) -> Unit) {
        val start = resumableBytes(file)
        if (start == file.sizeBytes) return onBytes(start)
        http.prepareGet(file.url) { if (start > 0) header(HttpHeaders.Range, "bytes=$start-") }
            .execute { save(it, file, start, onBytes) }
    }

    /** Deletes the `.part` (and its version note), so the next [fetch] starts from zero. */
    fun discard(file: ModelFile) {
        fs.delete(store.part(file.fileName), mustExist = false)
        fs.delete(store.partVersion(file.fileName), mustExist = false)
    }

    /** Bytes we can keep: 0 for a `.part` of another version or one larger than the file. */
    private fun resumableBytes(file: ModelFile): Long {
        fs.createDirectories(store.tmp)
        val part = store.part(file.fileName)
        val size = fs.metadataOrNull(part)?.size ?: 0L
        if (size > 0 && (partVersion(file) != file.version || size > file.sizeBytes)) discard(file)
        fs.write(store.partVersion(file.fileName)) { writeUtf8(file.version) }
        return fs.metadataOrNull(part)?.size ?: 0L
    }

    private fun partVersion(file: ModelFile): String? =
        fs.metadataOrNull(store.partVersion(file.fileName))?.let { fs.read(store.partVersion(file.fileName)) { readUtf8() } }

    private suspend fun save(response: HttpResponse, file: ModelFile, start: Long, onBytes: suspend (Long) -> Unit) {
        val part = store.part(file.fileName)
        when (response.status) {
            HttpStatusCode.PartialContent -> fs.appendingSink(part).buffer().use { copy(response.bodyAsChannel(), it, start, onBytes) }
            HttpStatusCode.OK -> fs.sink(part).buffer().use { copy(response.bodyAsChannel(), it, 0L, onBytes) }
            HttpStatusCode.RequestedRangeNotSatisfiable -> discardAndFail(file, "Server refused to resume ${file.fileName}")
            else -> throw ModelDownloadException(ModelFailure.NETWORK, "HTTP ${response.status.value} for ${file.fileName}")
        }
    }

    private fun discardAndFail(file: ModelFile, message: String): Nothing {
        discard(file)
        throw ModelDownloadException(ModelFailure.NETWORK, message)
    }

    private suspend fun copy(channel: ByteReadChannel, sink: BufferedSink, start: Long, onBytes: suspend (Long) -> Unit) {
        val buffer = ByteArray(CHUNK_BYTES)
        var written = start
        while (true) {
            val n = channel.readAvailable(buffer, 0, buffer.size)
            if (n < 0) break
            sink.write(buffer, 0, n)
            written += n
            onBytes(written)
        }
    }

    private companion object {
        const val CHUNK_BYTES = 64 * 1024
    }
}
