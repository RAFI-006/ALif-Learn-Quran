package com.alif.app.feature.micaccess.di

import com.alif.app.feature.micaccess.presentation.MicAccessViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val micAccessModule = module {
    viewModel { (glyph: String) -> MicAccessViewModel(glyph, get(), get(), get()) }
}
