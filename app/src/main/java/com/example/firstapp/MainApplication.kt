package com.example.firstapp

import android.app.Application
import com.example.firstapp.di.appModule
import com.example.firstapp.utils.SyncScheduler
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        
        startKoin {
            androidContext(this@MainApplication)
            modules(appModule)
        }
        
        SyncScheduler.setupPeriodicSync(this)
    }
}