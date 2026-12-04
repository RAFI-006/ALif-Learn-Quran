package com.alif.app.core.di

import androidx.room.Room
import com.alif.app.core.audio.AudioPlayer
import com.alif.app.core.audio.IosAudioPlayer
import com.alif.app.core.data.auth.GoogleIdTokenProvider
import com.alif.app.core.data.auth.IosGoogleIdTokenProvider
import com.alif.app.core.data.local.datastore.PreferencesKeys
import com.alif.app.core.data.local.datastore.createPreferencesDataStore
import com.alif.app.core.data.local.db.AlifDatabase
import com.alif.app.core.data.local.db.buildAlifDatabase
import com.alif.app.core.platform.IosMicPermission
import com.alif.app.core.platform.MicPermission
import com.alif.app.core.platform.appFilesDir
import com.alif.app.core.platform.iosDeviceInfo
import com.alif.app.core.data.content.ModelFiles
import com.alif.app.core.platform.modelsDir
import com.alif.app.ml.IosAudioRecorder
import com.alif.app.ml.IosOnnxPhonemeModel
import com.alif.app.ml.audio.AudioRecorder
import com.alif.app.core.sync.IosSyncScheduler
import com.alif.app.core.sync.SyncScheduler
import com.alif.app.ml.model.PhonemeModel
import com.alif.app.core.common.AppScope
import com.alif.app.ml.model.InProcessModelDownloadRunner
import com.alif.app.ml.model.ModelDownloadRunner
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

actual val platformModule = module {
    single<AlifDatabase> { buildAlifDatabase(Room.databaseBuilder<AlifDatabase>(name = "${appFilesDir()}/${AlifDatabase.FILE_NAME}")) }
    single { createPreferencesDataStore("${appFilesDir()}/${PreferencesKeys.FILE_NAME}") }
    single { iosDeviceInfo() }
    single<GoogleIdTokenProvider> { IosGoogleIdTokenProvider() }
    singleOf(::IosSyncScheduler) bind SyncScheduler::class
    single { ModelFiles(modelsDir()) }
    single<ModelDownloadRunner> { InProcessModelDownloadRunner(get(), get<AppScope>(), get()) }
    single<PhonemeModel> { IosOnnxPhonemeModel() }
    single<AudioRecorder> { IosAudioRecorder() }
    single<AudioPlayer> { IosAudioPlayer() }
    single<MicPermission> { IosMicPermission() }
}
