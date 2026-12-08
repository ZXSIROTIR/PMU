package com.ip312.labs

import android.app.Application
import com.ip312.labs.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class LabsApp : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@LabsApp)
            modules(appModule)
        }
    }
}
