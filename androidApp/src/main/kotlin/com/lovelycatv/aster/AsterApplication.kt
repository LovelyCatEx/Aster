package com.lovelycatv.aster

import android.app.Application
import com.lovelycatv.aster.db.createAsterDatabase
import com.lovelycatv.aster.di.appModule
import org.koin.core.context.startKoin

class AsterApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            modules(appModule(createAsterDatabase(applicationContext)))
        }
    }
}
