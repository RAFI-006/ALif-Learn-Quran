package com.alif.app.core.platform

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * RECORD_AUDIO at runtime. The request goes through the resumed activity's result registry, so it can
 * be asked from any screen (the Microphone Access screen, or the lesson mic) without wiring in MainActivity.
 */
class AndroidMicPermission(
    private val context: Context,
    private val activity: () -> Activity?,
) : MicPermission {

    override fun isGranted(): Boolean =
        ContextCompat.checkSelfPermission(context, RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

    override suspend fun request(): MicAccess {
        if (isGranted()) return MicAccess.GRANTED
        val host = activity() as? ComponentActivity ?: return MicAccess.DENIED
        return if (askSystem(host)) MicAccess.GRANTED else deniedAccess(host)
    }

    override fun openSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts(PACKAGE_SCHEME, context.packageName, null))
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    /** After a "no", Android only offers the dialog again while it still wants a rationale shown. */
    private fun deniedAccess(host: Activity): MicAccess =
        if (host.shouldShowRequestPermissionRationale(RECORD_AUDIO)) MicAccess.DENIED else MicAccess.BLOCKED

    private suspend fun askSystem(host: ComponentActivity): Boolean = suspendCancellableCoroutine { cont ->
        val launcher = PermissionRequest(cont).register(host)
        cont.invokeOnCancellation { launcher.unregister() }
        launcher.launch(RECORD_AUDIO)
    }

    /** One system dialog: resumes [cont] with the answer, then unregisters itself. */
    private class PermissionRequest(private val cont: CancellableContinuation<Boolean>) {
        private var launcher: ActivityResultLauncher<String>? = null

        fun register(host: ComponentActivity): ActivityResultLauncher<String> =
            host.activityResultRegistry.register(KEY, ActivityResultContracts.RequestPermission(), ::onResult)
                .also { launcher = it }

        private fun onResult(granted: Boolean) {
            launcher?.unregister()
            if (cont.isActive) cont.resume(granted)
        }
    }

    private companion object {
        const val RECORD_AUDIO = Manifest.permission.RECORD_AUDIO
        const val PACKAGE_SCHEME = "package"
        const val KEY = "alif_mic_permission"
    }
}
