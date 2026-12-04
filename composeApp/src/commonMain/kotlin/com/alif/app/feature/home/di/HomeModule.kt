package com.alif.app.feature.home.di

import com.alif.app.feature.home.domain.ObserveChapterProgressUseCase
import com.alif.app.feature.home.presentation.HomeViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val homeModule = module {
    factoryOf(::ObserveChapterProgressUseCase)   // for the returning-learner Home (next iteration)
    viewModelOf(::HomeViewModel)
}
