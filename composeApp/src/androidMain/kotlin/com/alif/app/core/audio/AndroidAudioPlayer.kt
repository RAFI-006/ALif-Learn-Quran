package com.alif.app.core.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** MediaPlayer, prepared asynchronously (no disk work on the main thread); released when done or cancelled. */
class AndroidAudioPlayer : AudioPlayer {

    override suspend fun play(filePath: String, rate: Float) {
        val player = MediaPlayer()
        try {
            awaitPlayback(player, filePath, rate)
        } finally {
            player.release()
        }
    }

    private suspend fun awaitPlayback(player: MediaPlayer, filePath: String, rate: Float) =
        suspendCancellableCoroutine { cont ->
            player.setAudioAttributes(SPEECH)
            player.setOnPreparedListener { it.startAt(rate) }
            player.setOnCompletionListener { cont.finish() }
            player.setOnErrorListener { _, what, extra -> cont.fail(what, extra) }
            player.setDataSource(filePath)
            player.prepareAsync()
        }

    /** Setting a non-zero speed on a prepared player also starts it; `start()` covers normal speed. */
    private fun MediaPlayer.startAt(rate: Float) {
        if (rate != NORMAL_RATE) playbackParams = playbackParams.setSpeed(rate)
        start()
    }

    private fun CancellableContinuation<Unit>.finish() {
        if (isActive) resume(Unit)
    }

    private fun CancellableContinuation<Unit>.fail(what: Int, extra: Int): Boolean {
        if (isActive) resumeWithException(IllegalStateException("MediaPlayer error $what/$extra"))
        return true
    }

    private companion object {
        const val NORMAL_RATE = 1f
        val SPEECH: AudioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
    }
}
