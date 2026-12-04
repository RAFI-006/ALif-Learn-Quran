package com.alif.app.feature.profile.di

import com.alif.app.feature.profile.presentation.ProfileViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** SignOutUseCase, ProfileRepository and DeviceInfo come from the core and platform modules. */
val profileModule = module { viewModelOf(::ProfileViewModel) }
