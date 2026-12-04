package com.alif.app.core.di

import android.content.Context
import androidx.room.Room
import com.alif.app.R
import com.alif.app.core.audio.AndroidAudioPlayer
import com.alif.app.core.audio.AudioPlayer
import com.alif.app.core.data.auth.CredentialManagerGoogleIdTokenProvider
import com.alif.app.core.data.auth.GoogleIdTokenProvider
import com.alif.app.core.data.local.datastore.PreferencesKeys
import com.alif.app.core.data.local.datastore.createPreferencesDataStore
import com.alif.app.core.data.local.db.AlifDatabase
import com.alif.app.core.data.local.db.buildAlifDatabase
import com.alif.app.core.platform.AndroidMicPermission
import com.alif.app.core.platform.MicPermission
import com.alif.app.core.platform.androidDeviceInfo
import com.alif.app.core.data.content.ModelFiles
import com.alif.app.core.platform.modelsDir
import com.alif.app.ml.AndroidAudioRecorder
import com.alif.app.ml.OnnxPhonemeModel
import com.alif.app.ml.audio.AudioRecorder
import com.alif.app.core.sync.SyncScheduler
import com.alif.app.core.sync.SyncWorker
import com.alif.app.core.sync.WorkManagerSyncScheduler
import com.alif.app.ml.model.PhonemeModel
import com.alif.app.ml.download.ModelDownloadNotifications
import com.alif.app.ml.download.ModelDownloadWorker
import com.alif.app.ml.download.WorkManagerModelDownloadRunner
import com.alif.app.ml.model.ModelDownloadRunner
import org.koin.androidx.workmanager.dsl.workerOf
import com.alif.app.platform.CurrentActivity
import org.koin.dsl.module

actual val platformModule = module {
    single<AlifDatabase> {
        val context = get<Context>()
        buildAlifDatabase(
            Room.databaseBuilder<AlifDatabase>(context, context.getDatabasePath(AlifDatabase.FILE_NAME).absolutePath)
        )
    }
    single { createPreferencesDataStore(get<Context>().filesDir.resolve(PreferencesKeys.FILE_NAME).absolutePath) }
    single { androidDeviceInfo(get()) }
    single<GoogleIdTokenProvider> {
        CredentialManagerGoogleIdTokenProvider({ CurrentActivity.activity }, get<Context>().getString(R.string.default_web_client_id))
    }
    single<SyncScheduler> { WorkManagerSyncScheduler(get()) }
    workerOf(::SyncWorker)
    single { ModelDownloadNotifications(get()) }
    single<ModelDownloadRunner> { WorkManagerModelDownloadRunner(get()) }
    workerOf(::ModelDownloadWorker)
    single { ModelFiles(modelsDir()) }
    single<PhonemeModel> { OnnxPhonemeModel() }
    single<AudioRecorder> { AndroidAudioRecorder() }
    single<AudioPlayer> { AndroidAudioPlayer() }
    single<MicPermission> { AndroidMicPermission(get(), { CurrentActivity.activity }) }
}
