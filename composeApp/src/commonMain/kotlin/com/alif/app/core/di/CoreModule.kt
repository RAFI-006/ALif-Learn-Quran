package com.alif.app.core.di

import com.alif.app.core.common.DefaultDispatcherProvider
import com.alif.app.core.common.DispatcherProvider
import com.alif.app.core.data.local.db.AlifDatabase
import com.alif.app.core.data.repository.ProfileRepositoryImpl
import com.alif.app.core.common.AppScope
import com.alif.app.core.data.repository.AuthRepositoryImpl
import com.alif.app.core.data.session.AuthUserIdProvider
import com.alif.app.core.data.session.UserIdProvider
import com.alif.app.core.data.repository.ProgressRepositoryImpl
import com.alif.app.core.domain.repository.AuthRepository
import com.alif.app.core.domain.repository.ProfileRepository
import com.alif.app.core.domain.repository.ProgressRepository
import com.alif.app.core.audio.EarconPlayer
import com.alif.app.core.audio.ResourceEarconPlayer
import com.alif.app.core.domain.usecase.GetProfileUseCase
import com.alif.app.core.domain.usecase.HasMicAccessUseCase
import com.alif.app.core.domain.usecase.ObserveTeacherUseCase
import com.alif.app.core.domain.usecase.OpenMicSettingsUseCase
import com.alif.app.core.domain.usecase.RequestMicAccessUseCase
import com.alif.app.core.domain.usecase.SaveAddressAsUseCase
import com.alif.app.core.domain.usecase.SaveAgeGroupUseCase
import com.alif.app.core.domain.usecase.SaveTeacherUseCase
import com.alif.app.core.domain.usecase.SaveTeachingLanguageUseCase
import com.alif.app.core.common.Clock
import com.alif.app.core.data.content.FileDownloader
import com.alif.app.core.data.content.FirestoreContentSync
import com.alif.app.core.data.content.KtorFileDownloader
import com.alif.app.core.data.content.VoiceFiles
import com.alif.app.core.data.remote.FirebaseVoiceRemoteDataSource
import com.alif.app.core.data.remote.VoiceRemoteDataSource
import com.alif.app.core.data.repository.VoiceLineRepositoryImpl
import com.alif.app.core.domain.repository.VoiceLineRepository
import com.alif.app.core.domain.usecase.SpeakUseCase
import com.alif.app.core.platform.appFilesDir
import com.alif.app.core.sync.VoicePrefetch
import com.alif.app.core.data.recording.RecordingFiles
import com.alif.app.core.data.remote.FirebaseRecordingRemoteDataSource
import com.alif.app.core.data.remote.RecordingRemoteDataSource
import com.alif.app.core.data.repository.RecordingRepositoryImpl
import com.alif.app.core.domain.repository.RecordingRepository
import com.alif.app.core.sync.RecordingUpload
import com.alif.app.core.data.remote.ContentRemoteDataSource
import com.alif.app.core.data.remote.FirestoreContentRemoteDataSource
import com.alif.app.core.data.remote.FirestoreUserRemoteDataSource
import com.alif.app.core.data.repository.ConfigRepositoryImpl
import com.alif.app.core.data.repository.ManifestRepositoryImpl
import com.alif.app.core.domain.repository.ConfigRepository
import com.alif.app.core.domain.repository.ManifestRepository
import com.alif.app.core.sync.ContentSync
import com.alif.app.core.data.remote.UserRemoteDataSource
import com.alif.app.core.data.sync.FirestoreSyncManager
import com.alif.app.core.domain.usecase.SignOutUseCase
import com.alif.app.core.platform.currentTimeMillis
import com.alif.app.core.sync.SyncTriggers
import com.alif.app.core.sync.SyncManager
import com.alif.app.ml.PronunciationEngine
import com.alif.app.core.platform.DownloadConditions
import com.alif.app.core.platform.PlatformDownloadConditions
import com.alif.app.ml.model.ModelDownloader
import com.alif.app.ml.model.ModelFilesInUse
import com.alif.app.ml.model.ModelInstaller
import com.alif.app.ml.model.ModelPlanner
import com.alif.app.ml.model.ModelRepository
import com.alif.app.ml.model.ModelRepositoryImpl
import com.alif.app.ml.model.ModelSessionProvider
import com.alif.app.ml.model.ModelStore
import com.alif.app.ml.model.modelDownloadDefaults
import okio.FileSystem
import okio.Path.Companion.toPath
import org.koin.core.qualifier.named
import io.ktor.client.HttpClient
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.binds
import org.koin.dsl.module

/**
 * Shared singletons. Platform-specific pieces (Room builder, DataStore file, ONNX model,
 * audio recorder) come from [platformModule] — Dependency Inversion via expect/actual.
 */
val coreModule = module {
    single<DispatcherProvider> { DefaultDispatcherProvider() }
    single { HttpClient() }                                   // engine picked per platform (OkHttp / Darwin)
    single { get<AlifDatabase>().profileDao() }
    single { get<AlifDatabase>().attemptDao() }
    single { get<AlifDatabase>().progressDao() }
    single { get<AlifDatabase>().sessionDao() }
    single { get<AlifDatabase>().feedbackDao() }
    single { get<AlifDatabase>().contentDao() }
    single { get<AlifDatabase>().voiceCacheDao() }
    single { get<AlifDatabase>().userDataDao() }
    singleOf(::AppScope)
    singleOf(::AuthRepositoryImpl) bind AuthRepository::class
    singleOf(::AuthUserIdProvider) bind UserIdProvider::class
    singleOf(::ProgressRepositoryImpl) bind ProgressRepository::class
    singleOf(::ProfileRepositoryImpl) bind ProfileRepository::class
    factoryOf(::GetProfileUseCase)                            // shared by splash + onboarding
    factoryOf(::ObserveTeacherUseCase)
    factoryOf(::SaveTeachingLanguageUseCase)                 // onboarding + Profile
    factoryOf(::SaveAddressAsUseCase)                        // onboarding + Profile
    factoryOf(::SaveAgeGroupUseCase)
    factoryOf(::SaveTeacherUseCase)
    single { Clock(::currentTimeMillis) }
    singleOf(::FirestoreUserRemoteDataSource) bind UserRemoteDataSource::class
    singleOf(::FirestoreContentRemoteDataSource) bind ContentRemoteDataSource::class
    singleOf(::KtorFileDownloader) bind FileDownloader::class
    singleOf(::ConfigRepositoryImpl) bind ConfigRepository::class
    singleOf(::ManifestRepositoryImpl) bind ManifestRepository::class
    singleOf(::FirestoreContentSync) bind ContentSync::class
    single { VoiceFiles("${appFilesDir()}/$VOICE_FOLDER") }
    singleOf(::FirebaseVoiceRemoteDataSource) bind VoiceRemoteDataSource::class
    singleOf(::VoiceLineRepositoryImpl) binds arrayOf(VoiceLineRepository::class, VoicePrefetch::class)
    factory { SpeakUseCase(get(), get(), get()) }             // every screen where the teacher talks
    single { RecordingFiles("${appFilesDir()}/$RECORDINGS_FOLDER".toPath()) }
    singleOf(::FirebaseRecordingRemoteDataSource) bind RecordingRemoteDataSource::class
    singleOf(::RecordingRepositoryImpl) binds arrayOf(RecordingRepository::class, RecordingUpload::class)
    singleOf(::FirestoreSyncManager) bind SyncManager::class
    singleOf(::SyncTriggers)
    factoryOf(::SignOutUseCase)
    single { ModelStore("${appFilesDir()}/$MODELS_FOLDER".toPath()) }
    single<FileSystem> { FileSystem.SYSTEM }
    single(named(MODEL_HTTP)) { HttpClient { modelDownloadDefaults() } }
    single<DownloadConditions> { PlatformDownloadConditions() }
    single { ModelDownloader(get(named(MODEL_HTTP)), get(), get()) }
    singleOf(::ModelPlanner)
    singleOf(::ModelSessionProvider) bind ModelFilesInUse::class
    singleOf(::ModelInstaller)
    singleOf(::ModelRepositoryImpl) bind ModelRepository::class
    singleOf(::PronunciationEngine)
    single<EarconPlayer> { ResourceEarconPlayer(get(), get(), "${appFilesDir()}/$EARCON_FOLDER") }
    factoryOf(::HasMicAccessUseCase)                          // navigation + Microphone Access screen
    factoryOf(::RequestMicAccessUseCase)                      // Microphone Access screen + lesson mic
    factoryOf(::OpenMicSettingsUseCase)
}

/** Downloaded ML files (`ModelStore`), under the app's private files. */
private const val MODELS_FOLDER = "models"

/** The HTTP client for the big model download (redirects, no total timeout). */
private const val MODEL_HTTP = "modelDownload"

/** Downloaded teacher lines, under the app's private files. */
private const val VOICE_FOLDER = "voice"

/** Beta voice collection: WAVs waiting for upload, under the app's private files. */
private const val RECORDINGS_FOLDER = "recordings"

/** Mic chimes copied out of the app resources so the platform players can open them. */
private const val EARCON_FOLDER = "earcons"

/** Provides: AlifDatabase, DataStore<Preferences>, DeviceInfo, GoogleIdTokenProvider, SyncScheduler, ModelFiles, ModelDownloadRunner, PhonemeModel, AudioRecorder, AudioPlayer, MicPermission. */
expect val platformModule: Module
