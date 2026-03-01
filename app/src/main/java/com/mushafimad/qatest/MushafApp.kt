package com.mushafimad.qatest

import android.app.Application
import com.mushafimad.core.di.coreModule
import com.mushafimad.ui.di.uiModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class MushafApp : Application() {
    override fun onCreate() {
        super.onCreate()
        
        startKoin {
            androidLogger(Level.ERROR)
            androidContext(this@MushafApp)
            modules(coreModule, uiModule)
        }
    }
}
