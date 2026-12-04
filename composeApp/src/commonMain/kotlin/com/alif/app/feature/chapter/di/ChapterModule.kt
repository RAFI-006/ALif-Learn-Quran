package com.alif.app.feature.chapter.di

import com.alif.app.feature.chapter.domain.IsVoiceReadyUseCase
import com.alif.app.feature.chapter.domain.ObserveChapterOverviewUseCase
import com.alif.app.feature.chapter.presentation.ChapterViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val chapterModule = module {
    factory { ObserveChapterOverviewUseCase(get()) }
    factory { IsVoiceReadyUseCase(get()) }
    viewModelOf(::ChapterViewModel)
}
