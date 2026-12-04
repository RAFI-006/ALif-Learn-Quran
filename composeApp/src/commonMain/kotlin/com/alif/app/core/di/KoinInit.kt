package com.alif.app.core.di

import com.alif.app.feature.auth.di.authModule
import com.alif.app.feature.chapter.di.chapterModule
import com.alif.app.feature.home.di.homeModule
import com.alif.app.feature.lesson.di.lessonModule
import com.alif.app.feature.micaccess.di.micAccessModule
import com.alif.app.feature.onboarding.di.onboardingModule
import com.alif.app.feature.profile.di.profileModule
import com.alif.app.feature.splash.di.splashModule
import com.alif.app.core.sync.SyncTriggers
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

/** Called once per platform (Android Application / iOS MainViewController). */
fun initKoin(appDeclaration: KoinAppDeclaration = {}) = startKoin {
    appDeclaration()
    modules(
        platformModule,
        firebaseModule,
        coreModule,
        splashModule,
        authModule,
        onboardingModule,
        homeModule,
        chapterModule,
        lessonModule,
        micAccessModule,
        profileModule,
    )
}.also { it.koin.get<SyncTriggers>().start() }
