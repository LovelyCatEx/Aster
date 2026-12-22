package com.lovelycatv.aster

import android.app.Application
import com.lovelycatv.aster.db.AsterDatabase
import com.lovelycatv.aster.db.createAsterDatabase

class AsterApplication : Application() {
    val database: AsterDatabase by lazy { createAsterDatabase(applicationContext) }
}
