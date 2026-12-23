package com.lovelycatv.aster

import android.app.Application
import com.lovelycatv.aster.autofill.AndroidAutofillContext
import com.lovelycatv.aster.crypto.AndroidBiometricContext
import com.lovelycatv.aster.db.createAsterDatabase
import com.lovelycatv.aster.di.appModule
import org.koin.core.context.startKoin

class AsterApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AndroidAutofillContext.applicationContext = applicationContext
        AndroidBiometricContext.applicationContext = applicationContext
        startKoin {
            modules(appModule(createAsterDatabase(applicationContext)))
        }
    }
}
