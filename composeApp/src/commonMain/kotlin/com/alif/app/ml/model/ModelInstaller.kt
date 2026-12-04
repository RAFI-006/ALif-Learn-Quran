package com.alif.app.ml.model

import com.alif.app.core.common.Clock
import com.alif.app.core.domain.repository.ContentItem
import com.alif.app.core.domain.repository.InstalledFile
import com.alif.app.core.domain.repository.ManifestRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import okio.FileSystem
import okio.HashingSink
import okio.Path
import okio.Path.Companion.toPath
import okio.blackholeSink
import okio.buffer
import okio.use

/** What the installer reports while it works. */
sealed interface InstallProgress {
    data class Downloading(val bytesDone: Long, val bytesTotal: Long) : InstallProgress
    data object Verifying : InstallProgress
}

sealed interface InstallResult {
    data object Installed : InstallResult
    data class Failed(val reason: ModelFailure) : InstallResult
}

/** The files ONNX has open right now; their folders are never deleted. */
fun interface ModelFilesInUse {
    fun pathsInUse(): Set<String>
}

/**
 * Downloads every file the ready check says is missing (meta, scorer, then model), checks size + sha256,
 * moves them into `<version>/` folders, records them in ONE Room transaction, then deletes old version
 * folders. A file is never recorded (so never used) before its checksum passed.
 */
class ModelInstaller(
    private val planner: ModelPlanner,
    private val downloader: ModelDownloader,
    private val manifests: ManifestRepository,
    private val fs: FileSystem,
    private val store: ModelStore,
    private val inUse: ModelFilesInUse,
    private val clock: Clock,
) {
    suspend fun install(onProgress: suspend (InstallProgress) -> Unit): InstallResult = try {
        installMissing(planner.plan().downloads, onProgress)
        InstallResult.Installed
    } catch (e: CancellationException) {
        throw e
    } catch (e: ModelDownloadException) {
        InstallResult.Failed(e.reason)
    } catch (e: Exception) {
        InstallResult.Failed(ModelFailure.UNKNOWN)
    }

    /** Deletes version folders nothing points at any more (installed rows and open ONNX files are kept). */
    suspend fun cleanup() {
        val keep = keptFolders()
        fs.listOrNull(store.root).orEmpty()
            .filter { fs.metadataOrNull(it)?.isDirectory == true && it.normalized() !in keep }
            .forEach(fs::deleteRecursively)
    }

    private suspend fun installMissing(files: List<ModelFile>, onProgress: suspend (InstallProgress) -> Unit) {
        if (files.isEmpty()) return cleanup()
        val progress = ProgressThrottle(files.sumOf { it.sizeBytes }, clock, onProgress)
        files.forEach { fetchWithRetries(it, progress) }
        onProgress(InstallProgress.Verifying)
        files.forEach { verifyOrFetchOnce(it, progress, onProgress) }
        manifests.saveInstalled(files.map(::moveIntoPlace))
        cleanup()
    }

    /** Network errors: up to [MAX_RETRIES] more tries with back-off; each one resumes the `.part`. */
    private suspend fun fetchWithRetries(file: ModelFile, progress: ProgressThrottle) {
        var retries = 0
        while (true) {
            try {
                return downloader.fetch(file) { progress.report(file.item, it) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (retries >= MAX_RETRIES) throw e.asDownloadFailure()
            }
            retries++
            delay(BACKOFF_BASE_MS shl (retries - 1))
        }
    }

    /** A wrong size or hash deletes the `.part` and downloads it once more; a second mismatch fails. */
    private suspend fun verifyOrFetchOnce(file: ModelFile, progress: ProgressThrottle, onProgress: suspend (InstallProgress) -> Unit) {
        if (isIntact(file)) return
        downloader.discard(file)
        progress.report(file.item, 0L)
        fetchWithRetries(file, progress)
        onProgress(InstallProgress.Verifying)
        if (!isIntact(file)) {
            downloader.discard(file)
            throw ModelDownloadException(ModelFailure.CHECKSUM, "Checksum mismatch for ${file.fileName}")
        }
    }

    private fun isIntact(file: ModelFile): Boolean {
        val part = store.part(file.fileName)
        return fs.metadataOrNull(part)?.size == file.sizeBytes && sha256Of(part).equals(file.sha256, ignoreCase = true)
    }

    /** Streams the file through a hashing sink, so a 299 MB model never sits in memory. */
    private fun sha256Of(path: Path): String = HashingSink.sha256(blackholeSink()).use { hashing ->
        fs.source(path).buffer().use { it.readAll(hashing) }
        hashing.hash.hex()
    }

    private fun moveIntoPlace(file: ModelFile): InstalledFile {
        val target = store.installed(file.version, file.fileName)
        fs.createDirectories(requireNotNull(target.parent) { "Installed file needs a folder" })
        fs.atomicMove(store.part(file.fileName), target)
        fs.delete(store.partVersion(file.fileName), mustExist = false)
        return InstalledFile(file.item, file.version, target.toString())
    }

    private suspend fun keptFolders(): Set<Path> {
        val installed = ContentItem.entries.mapNotNull { manifests.installed(it)?.path }
        return (installed + inUse.pathsInUse()).mapNotNull { it.toPath().parent?.normalized() }.toSet() + store.tmp.normalized()
    }

    private fun Exception.asDownloadFailure(): ModelDownloadException =
        this as? ModelDownloadException ?: ModelDownloadException(ModelFailure.NETWORK, message ?: "Download failed")

    private companion object {
        const val MAX_RETRIES = 3
        const val BACKOFF_BASE_MS = 2_000L
    }
}

/** Reports progress at most every 1% or every 250 ms, whichever comes first. */
private class ProgressThrottle(
    private val total: Long,
    private val clock: Clock,
    private val onProgress: suspend (InstallProgress) -> Unit,
) {
    private val bytesPerFile = mutableMapOf<ContentItem, Long>()
    private var lastBytes = -1L
    private var lastAt = 0L

    suspend fun report(item: ContentItem, fileBytes: Long) {
        bytesPerFile[item] = fileBytes
        val done = bytesPerFile.values.sum()
        val now = clock.now()
        if (!isDue(done, now)) return
        lastBytes = done
        lastAt = now
        onProgress(InstallProgress.Downloading(done, total))
    }

    private fun isDue(done: Long, now: Long): Boolean =
        lastBytes < 0 || done == total || (done - lastBytes) * PERCENT >= total || now - lastAt >= INTERVAL_MS

    private companion object {
        const val PERCENT = 100L
        const val INTERVAL_MS = 250L
    }
}
