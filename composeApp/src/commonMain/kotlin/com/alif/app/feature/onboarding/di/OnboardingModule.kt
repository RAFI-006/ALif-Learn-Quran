package com.alif.app.feature.onboarding.di

import com.alif.app.feature.onboarding.domain.CompleteOnboardingUseCase
import com.alif.app.feature.onboarding.presentation.AgeViewModel
import com.alif.app.feature.onboarding.presentation.GenderViewModel
import com.alif.app.feature.onboarding.presentation.LanguageViewModel
import com.alif.app.feature.onboarding.presentation.WelcomeViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** Welcome + the three onboarding steps: one ViewModel per screen, saving through use cases (the save use cases are shared, in the core module). */
val onboardingModule = module {
    factoryOf(::CompleteOnboardingUseCase)
    viewModelOf(::WelcomeViewModel)
    viewModelOf(::LanguageViewModel)
    viewModelOf(::GenderViewModel)
    viewModelOf(::AgeViewModel)
}
