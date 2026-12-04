package com.alif.app.testing

import com.alif.app.core.audio.AudioPlayer
import com.alif.app.core.audio.Earcon
import com.alif.app.core.audio.EarconPlayer
import com.alif.app.core.data.local.db.dao.VoiceCacheDao
import com.alif.app.core.data.local.db.entity.VoiceCacheEntity
import com.alif.app.core.data.remote.VoiceRemoteDataSource
import com.alif.app.core.data.remote.model.VoiceLineDto
import com.alif.app.core.data.remote.model.VoiceLinesDto
import com.alif.app.core.domain.model.Teacher
import com.alif.app.core.domain.model.VoiceLine
import com.alif.app.core.domain.repository.VoiceLineRepository
import com.alif.app.core.platform.MicAccess
import com.alif.app.core.platform.MicPermission
import kotlinx.coroutines.awaitCancellation

class FakeVoiceCacheDao : VoiceCacheDao {
    val rows = mutableMapOf<Triple<String, String, String>, VoiceCacheEntity>()

    override suspend fun get(teacherId: String, lang: String, key: String) = rows[Triple(teacherId, lang, key)]
    override suspend fun all(teacherId: String, lang: String) = rows.values.filter { it.teacherId == teacherId && it.lang == lang }
    override suspend fun upsert(entity: VoiceCacheEntity) { rows[Triple(entity.teacherId, entity.lang, entity.key)] = entity }
    override suspend fun delete(teacherId: String, lang: String, key: String) { rows.remove(Triple(teacherId, lang, key)) }
    override suspend fun markPlayed(teacherId: String, lang: String, key: String, at: Long) {
        get(teacherId, lang, key)?.let { upsert(it.copy(lastPlayedAt = at)) }
    }
}

/** The voice functions: [lines] is the server's `responses` text; [failing] keys fail in a batch. */
class FakeVoiceRemote(var lines: Map<String, String> = emptyMap()) : VoiceRemoteDataSource {
    var offline = false
    var failing: Set<String> = emptySet()
    val singleCalls = mutableListOf<String>()
    val batchCalls = mutableListOf<List<String>>()

    override suspend fun getVoiceLine(teacherId: String, lang: String, key: String): VoiceLineDto {
        singleCalls += key
        check(!offline) { "offline" }
        return dto(teacherId, lang, key)
    }

    override suspend fun getVoiceLines(teacherId: String, lang: String, keys: List<String>): VoiceLinesDto {
        batchCalls += keys
        check(!offline) { "offline" }
        val ok = keys.filter { it in lines && it !in failing }
        return VoiceLinesDto(lines = ok.map { dto(teacherId, lang, it) }, failed = keys.filter { it in failing })
    }

    override suspend fun downloadUrl(storagePath: String) = "https://storage.test/$storagePath"

    private fun dto(teacherId: String, lang: String, key: String): VoiceLineDto {
        val text = requireNotNull(lines[key]) { "no line $key" }
        val hash = text.hashCode().toUInt().toString(HEX)
        return VoiceLineDto(key = key, text = text, hash = hash, storagePath = "tts/$teacherId/$lang/$hash.mp3")
    }

    private companion object {
        const val HEX = 16
    }
}

/** Records what was played. [fails] = the file can't be played; [hangs] = plays until cancelled. */
class FakeAudioPlayer : AudioPlayer {
    val played = mutableListOf<Pair<String, Float>>()
    var fails = false
    var hangs = false
    var wasCancelled = false

    override suspend fun play(filePath: String, rate: Float) {
        played += filePath to rate
        check(!fails) { "can't play" }
        if (hangs) hang()
    }

    private suspend fun hang() {
        try {
            awaitCancellation()
        } finally {
            wasCancelled = true
        }
    }
}

/** English lines (key → text), each with an audio file unless its key is in [captionOnly]. */
class FakeVoiceLineRepository(
    private val lines: Map<String, String> = emptyMap(),
    private val captionOnly: Set<String> = emptySet(),
) : VoiceLineRepository {
    override suspend fun resolveLanguage(preferred: String) = "en"
    override suspend fun keys(lang: String) = lines.keys
    override suspend fun line(teacher: Teacher, lang: String, key: String) =
        lines[key]?.let { VoiceLine(key, it, filePath = if (key in captionOnly) null else "/voice/$key.mp3") }
}

/** Records which chimes played, in order. */
class FakeEarconPlayer : EarconPlayer {
    val played = mutableListOf<Earcon>()

    override suspend fun play(earcon: Earcon) {
        played += earcon
    }
}

/** Microphone permission the test controls: [nextAnswer] is what the next system dialog returns. */
class FakeMicPermission(var granted: Boolean = true, var nextAnswer: MicAccess = MicAccess.GRANTED) : MicPermission {
    var requests = 0
    var settingsOpened = 0

    override fun isGranted() = granted

    override suspend fun request(): MicAccess {
        if (granted) return MicAccess.GRANTED
        requests++
        granted = nextAnswer == MicAccess.GRANTED
        return nextAnswer
    }

    override fun openSettings() {
        settingsOpened++
    }
}
