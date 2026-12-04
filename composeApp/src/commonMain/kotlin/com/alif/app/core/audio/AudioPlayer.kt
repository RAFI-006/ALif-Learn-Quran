package com.alif.app.core.audio

/**
 * Plays one local audio file. Platform implementations: androidMain (MediaPlayer), iosMain (AVAudioPlayer).
 */
interface AudioPlayer {
    /**
     * Plays [filePath] at [rate] (1 = normal) and returns when it ends. Cancelling the caller stops playback.
     * Throws if the file can't be played.
     */
    suspend fun play(filePath: String, rate: Float)
}
