package com.alif.app.core.platform

import kotlinx.coroutines.suspendCancellableCoroutine
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionRecordPermissionDenied
import platform.AVFAudio.AVAudioSessionRecordPermissionGranted
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import kotlin.coroutines.resume

/**
 * AVAudioSession record permission. iOS asks only once; after a "no" the learner must use Settings.
 * Needs `NSMicrophoneUsageDescription` in the iOS app's Info.plist (see iosApp/README.md).
 */
class IosMicPermission : MicPermission {

    override fun isGranted(): Boolean = session.recordPermission == AVAudioSessionRecordPermissionGranted

    override suspend fun request(): MicAccess = when (session.recordPermission) {
        AVAudioSessionRecordPermissionGranted -> MicAccess.GRANTED
        AVAudioSessionRecordPermissionDenied -> MicAccess.BLOCKED
        else -> askSystem()
    }

    override fun openSettings() {
        val url = NSURL.URLWithString(UIApplicationOpenSettingsURLString) ?: return
        UIApplication.sharedApplication.openURL(url, emptyMap<Any?, Any>(), null)
    }

    private suspend fun askSystem(): MicAccess = suspendCancellableCoroutine { cont ->
        session.requestRecordPermission { granted -> cont.resume(if (granted) MicAccess.GRANTED else MicAccess.BLOCKED) }
    }

    private val session: AVAudioSession get() = AVAudioSession.sharedInstance()
}
