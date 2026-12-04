package com.alif.app

import android.app.Application
import com.alif.app.core.di.initKoin
import com.alif.app.platform.AndroidContextHolder
import com.alif.app.platform.CurrentActivity
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.koin.workManagerFactory

class AlifApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AndroidContextHolder.context = this
        registerActivityLifecycleCallbacks(CurrentActivity)
        initKoin {
            androidContext(this@AlifApplication)
            workManagerFactory()
        }
    }
}
