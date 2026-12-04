package com.alif.app.core.data.content

import com.alif.app.core.common.Sha256
import io.ktor.client.HttpClient
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.contentLength
import io.ktor.http.isSuccess
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.readAvailable
import kotlinx.io.Sink
import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem

/** Streams to `<target>.part`, hashing on the way; checks HTTP status and sha256, then moves into place. */
class KtorFileDownloader(private val http: HttpClient) : FileDownloader {

    override suspend fun download(url: String, sha256: String?, target: Path, onProgress: (Float) -> Unit) {
        target.parent?.let(SystemFileSystem::createDirectories)
        val part = Path("$target$PART_SUFFIX")
        val actual = http.prepareGet(url).execute { response ->
            // Without this, an error page (e.g. a 401 body) would be saved as the file.
            check(response.status.isSuccess()) { "Download failed: HTTP ${response.status.value}" }
            SystemFileSystem.sink(part).buffered().use { copy(response.bodyAsChannel(), it, response.contentLength(), onProgress) }
        }
        verify(part, sha256, actual)
        SystemFileSystem.atomicMove(part, target)
    }

    private suspend fun copy(channel: ByteReadChannel, sink: Sink, total: Long?, onProgress: (Float) -> Unit): String {
        val hash = Sha256()
        val buffer = ByteArray(BUFFER_BYTES)
        var done = 0L
        while (!channel.isClosedForRead) {
            val n = channel.readAvailable(buffer, 0, buffer.size)
            if (n <= 0) continue
            sink.write(buffer, 0, n)
            hash.update(buffer, 0, n)
            done += n
            if (total != null && total > 0) onProgress(done.toFloat() / total)
        }
        return hash.hexDigest()
    }

    private fun verify(part: Path, expected: String?, actual: String) {
        if (expected == null || expected.equals(actual, ignoreCase = true)) return
        SystemFileSystem.delete(part, mustExist = false)
        error("Checksum mismatch: expected $expected, got $actual")
    }

    private companion object {
        const val PART_SUFFIX = ".part"
        const val BUFFER_BYTES = 64 * 1024
    }
}
