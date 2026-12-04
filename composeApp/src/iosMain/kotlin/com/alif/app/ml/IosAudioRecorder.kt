package com.alif.app.ml

import com.alif.app.ml.audio.AudioRecorder

/**
 * iOS recording — TODO: AVAudioSession (record category) + AVAudioEngine input tap,
 * convert to 16 kHz mono float, same voice-activity rules as AndroidAudioRecorder.
 * Add NSMicrophoneUsageDescription to iosApp/Info.plist.
 */
class IosAudioRecorder : AudioRecorder {
    override suspend fun recordUtterance(maxMillis: Long, silenceStopMillis: Long, onLevel: (Float) -> Unit): FloatArray? =
        TODO("iOS recorder not implemented yet")

    override fun cancel() = Unit
}
