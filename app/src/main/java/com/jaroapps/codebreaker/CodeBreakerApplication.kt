package com.jaroapps.codebreaker

import android.app.Application
import com.jaroapps.codebreaker.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class CodeBreakerApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@CodeBreakerApplication)
            modules(appModules)
        }
    }
}
