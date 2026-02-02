package com.apptech.bodyscan

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.core.context.GlobalContext.startKoin
import org.koin.dsl.module

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@App)
            modules(appModule)
        }
    }

    val appModule = module {
        single { TTSManager(get()) }
        single { RotationTracker() }
        single { CalibrationEngine }
        single { MeasurementEngine }
        viewModel { CameraViewModel() }
    }
}