package com.alif.app.core.data.repository

import com.alif.app.core.common.AppError
import com.alif.app.core.common.AppResult
import com.alif.app.core.common.Clock
import com.alif.app.core.common.runCatchingApp
import com.alif.app.core.data.content.FileDownloader
import com.alif.app.core.data.content.VoiceFiles
import com.alif.app.core.data.local.db.dao.ContentDao
import com.alif.app.core.data.local.db.dao.VoiceCacheDao
import com.alif.app.core.data.local.db.entity.VoiceCacheEntity
import com.alif.app.core.data.mapper.toCacheEntity
import com.alif.app.core.data.remote.VoiceRemoteDataSource
import com.alif.app.core.data.remote.model.VoiceLineDto
import com.alif.app.core.domain.model.Teacher
import com.alif.app.core.domain.model.TeachingLanguage
import com.alif.app.core.domain.model.VoiceLine
import com.alif.app.core.domain.repository.ProfileRepository
import com.alif.app.core.domain.repository.VoiceLineRepository
import com.alif.app.core.sync.VoicePrefetch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlin.coroutines.cancellation.CancellationException

/**
 * Schema §6, three levels: (1) `voice_cache` row with the same text and the file present → offline;
 * (2) `getVoiceLine` returns the Storage path (the function makes the MP3 with ElevenLabs only if
 * Storage doesn't have it yet) → download as `{hash}.mp3`, upsert the cache; (3) no luck → caption only.
 */
class VoiceLineRepositoryImpl(
    private val content: ContentDao,
    private val cache: VoiceCacheDao,
    private val remote: VoiceRemoteDataSource,
    private val downloader: FileDownloader,
    private val files: VoiceFiles,
    private val profiles: ProfileRepository,
    private val clock: Clock,
) : VoiceLineRepository, VoicePrefetch {

    override suspend fun resolveLanguage(preferred: String): String =
        if (content.linesVersion(preferred) != null) preferred else FALLBACK_LANGUAGE

    override suspend fun keys(lang: String): Set<String> = content.lines(lang).map { it.key }.toSet()

    override suspend fun line(teacher: Teacher, lang: String, key: String): VoiceLine? {
        val text = content.line(lang, key)?.text ?: return null
        val cached = cache.get(teacher.id, lang, key)
        if (cached != null && cached.isFreshFor(text)) return playFromCache(cached)
        val fetched = withTimeoutOrNull(FETCH_TIMEOUT_MS) { fetchOrNull(teacher.id, lang, key, cached) }
        return fetched?.let { VoiceLine(key, it.text, it.filePath) } ?: VoiceLine(key, text, filePath = null)
    }

    override suspend fun prefetch(): AppResult<Int> = runCatchingApp({ AppError.Network(it.message) }) {
        val profile = profiles.observeProfile().first()
        val teacherId = profile.teacher.id
        val lang = resolveLanguage(profile.teachingLanguage.code)
        val missing = missingKeys(teacherId, lang)
        missing.chunked(MAX_KEYS_PER_BATCH).sumOf { downloadBatch(teacherId, lang, it) }
    }

    private suspend fun playFromCache(cached: VoiceCacheEntity): VoiceLine {
        cache.markPlayed(cached.teacherId, cached.lang, cached.key, clock.now())
        return VoiceLine(cached.key, cached.text, cached.filePath)
    }

    /** Keys whose line isn't cached, whose text changed on the server, or whose file was deleted. */
    private suspend fun missingKeys(teacherId: String, lang: String): List<String> {
        val cached = cache.all(teacherId, lang).associateBy { it.key }
        return content.lines(lang).filterNot { cached[it.key]?.isFreshFor(it.text) == true }.map { it.key }
    }

    private suspend fun downloadBatch(teacherId: String, lang: String, keys: List<String>): Int {
        val reply = remote.getVoiceLines(teacherId, lang, keys)
        val previous = cache.all(teacherId, lang).associateBy { it.key }
        return reply.lines.count { downloadOrNull(teacherId, lang, it, previous[it.key]) != null }
    }

    private suspend fun fetchOrNull(teacherId: String, lang: String, key: String, previous: VoiceCacheEntity?): VoiceCacheEntity? =
        catchingAll { download(teacherId, lang, remote.getVoiceLine(teacherId, lang, key), previous) }

    private suspend fun downloadOrNull(teacherId: String, lang: String, line: VoiceLineDto, previous: VoiceCacheEntity?): VoiceCacheEntity? =
        catchingAll { download(teacherId, lang, line, previous) }

    private suspend fun download(teacherId: String, lang: String, line: VoiceLineDto, previous: VoiceCacheEntity?): VoiceCacheEntity {
        val target = files.file(teacherId, lang, line.hash)
        downloader.download(remote.downloadUrl(line.storagePath), sha256 = null, target = target) {}
        val entity = line.toCacheEntity(teacherId, lang, target.toString(), fileSize(target), clock.now())
        cache.upsert(entity)
        previous?.filePath?.takeIf { it != entity.filePath }?.let { SystemFileSystem.delete(Path(it), mustExist = false) }
        return entity
    }

    private fun VoiceCacheEntity.isFreshFor(currentText: String): Boolean =
        text == currentText && SystemFileSystem.exists(Path(filePath))

    private fun fileSize(path: Path): Long = SystemFileSystem.metadataOrNull(path)?.size ?: 0L

    /** One line failing (offline, missing in Storage) must not stop the others; cancellation still stops. */
    private suspend fun <T> catchingAll(block: suspend () -> T): T? =
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }

    private companion object {
        /** Lines exist in English first; other languages fall back to it until their lines are published. */
        val FALLBACK_LANGUAGE = TeachingLanguage.ENGLISH.code

        /** Same limit as `MAX_KEYS_PER_BATCH` in the Cloud Function. */
        const val MAX_KEYS_PER_BATCH = 300

        /** A missing line during a lesson waits this long at most, then the caption shows without sound. */
        const val FETCH_TIMEOUT_MS = 4_000L
    }
}
