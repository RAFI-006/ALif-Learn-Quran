package com.alif.app.feature.auth.di

import com.alif.app.feature.auth.domain.SignInWithGoogleUseCase
import com.alif.app.feature.auth.presentation.SignInViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val authModule = module {
    factoryOf(::SignInWithGoogleUseCase)
    viewModelOf(::SignInViewModel)
}
