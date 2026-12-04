package com.alif.app.core.domain.usecase

import com.alif.app.core.audio.AudioPlayer
import com.alif.app.core.domain.model.Speech
import com.alif.app.core.domain.model.VoiceLine
import com.alif.app.core.domain.model.VoicePlaylist
import com.alif.app.core.domain.repository.ProfileRepository
import com.alif.app.core.domain.repository.VoiceLineRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlin.coroutines.cancellation.CancellationException
import kotlin.random.Random

/**
 * The teacher says a [Speech]: builds the playlist (schema §3.6) in the learner's language and voice,
 * then plays each line in turn. [onLine] runs as each line starts (caption + avatar). A line without
 * audio shows its caption for a reading pause instead. Cancel the caller to stop talking.
 */
class SpeakUseCase(
    private val voices: VoiceLineRepository,
    private val player: AudioPlayer,
    private val profiles: ProfileRepository,
    private val random: Random = Random.Default,
) {
    /** `false` = nothing to say (no lines on the phone yet), so the caller keeps its own caption. */
    suspend operator fun invoke(speech: Speech, onLine: (VoiceLine) -> Unit): Boolean {
        val profile = profiles.observeProfile().first()
        val lang = voices.resolveLanguage(profile.teachingLanguage.code)
        var spoke = false
        for (key in VoicePlaylist.keysFor(speech, voices.keys(lang), random)) {
            val line = voices.line(profile.teacher, lang, key) ?: continue
            say(line, onLine, profile.voiceSpeed.rate)
            spoke = true
        }
        return spoke
    }

    private suspend fun say(line: VoiceLine, onLine: (VoiceLine) -> Unit, rate: Float) {
        onLine(line)
        val played = line.filePath?.let { playOrFalse(it, rate) } ?: false
        if (!played) delay(readingPauseMs(line.caption))
    }

    private suspend fun playOrFalse(path: String, rate: Float): Boolean =
        try {
            player.play(path, rate)
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }

    private fun readingPauseMs(caption: String): Long =
        (caption.length * MS_PER_CHARACTER).coerceIn(MIN_PAUSE_MS, MAX_PAUSE_MS)

    private companion object {
        /** Roughly a calm reading speed, so a caption-only line stays up long enough to read. */
        const val MS_PER_CHARACTER = 60L
        const val MIN_PAUSE_MS = 1_500L
        const val MAX_PAUSE_MS = 5_000L
    }
}
