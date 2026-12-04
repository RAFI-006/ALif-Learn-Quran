package com.alif.app.feature.lesson.di

import com.alif.app.feature.lesson.domain.CancelModelDownloadUseCase
import com.alif.app.feature.lesson.domain.EnsureModelUseCase
import com.alif.app.feature.lesson.domain.ObserveLetterProgressUseCase
import com.alif.app.feature.lesson.domain.ObserveModelStateUseCase
import com.alif.app.feature.lesson.domain.ObserveVoiceCollectionUseCase
import com.alif.app.feature.lesson.domain.RetryModelDownloadUseCase
import com.alif.app.feature.lesson.domain.PrepareModelUseCase
import com.alif.app.feature.lesson.domain.RecordAndScoreUseCase
import com.alif.app.feature.lesson.domain.SaveLetterResultUseCase
import com.alif.app.feature.lesson.domain.SaveRecordingUseCase
import com.alif.app.feature.lesson.domain.ScoreHandwritingUseCase
import com.alif.app.feature.lesson.presentation.LessonViewModel
import com.alif.app.feature.lesson.presentation.VoiceSetupViewModel
import com.alif.app.feature.lesson.presentation.WritingViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val lessonModule = module {
    factoryOf(::PrepareModelUseCase)
    factoryOf(::ObserveModelStateUseCase)
    factoryOf(::ObserveVoiceCollectionUseCase)
    factoryOf(::EnsureModelUseCase)
    factoryOf(::RetryModelDownloadUseCase)
    factoryOf(::CancelModelDownloadUseCase)
    factoryOf(::SaveRecordingUseCase)
    factoryOf(::RecordAndScoreUseCase)
    factoryOf(::SaveLetterResultUseCase)
    factoryOf(::ObserveLetterProgressUseCase)
    factoryOf(::ScoreHandwritingUseCase)
    viewModel { (glyph: String) -> LessonViewModel(glyph, get(), get(), get(), get(), get(), get(), get(), get(), get(), get()) }
    viewModel { (glyph: String) -> VoiceSetupViewModel(glyph, get(), get(), get(), get(), get(), get(), get()) }
    viewModel { (glyph: String) -> WritingViewModel(glyph, get()) }
}
