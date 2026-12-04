package com.alif.app.core.audio

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.delay
import platform.AVFAudio.AVAudioPlayer
import platform.Foundation.NSURL

/**
 * AVAudioPlayer; waits for the clip's length instead of a delegate (lines are a few seconds long).
 * Not tried on a device yet (iOS phase): the audio session category is set together with the recorder.
 */
@OptIn(ExperimentalForeignApi::class)
class IosAudioPlayer : AudioPlayer {

    override suspend fun play(filePath: String, rate: Float) {
        val player = AVAudioPlayer(contentsOfURL = NSURL.fileURLWithPath(filePath), error = null)
        player.enableRate = true
        player.rate = rate
        check(player.prepareToPlay() && player.play()) { "Can't play $filePath" }
        try {
            delay((player.duration / rate * MILLIS_PER_SECOND).toLong())
        } finally {
            player.stop()
        }
    }

    private companion object {
        const val MILLIS_PER_SECOND = 1000.0
    }
}
