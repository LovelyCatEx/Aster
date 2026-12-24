package com.lovelycatv.aster.di

import com.lovelycatv.aster.backup.BackupService
import com.lovelycatv.aster.db.AsterDatabase
import com.lovelycatv.aster.db.service.EnumDefinitionService
import com.lovelycatv.aster.db.service.ItemService
import com.lovelycatv.aster.db.service.PreferenceService
import com.lovelycatv.aster.db.service.TypeDefinitionService
import com.lovelycatv.aster.db.service.VaultService
import com.lovelycatv.aster.db.service.VaultSession
import org.koin.core.module.Module
import org.koin.dsl.module

fun appModule(database: AsterDatabase): Module = module {
    single { database }
    single { VaultSession() }
    single { VaultService(get(), get()) }
    single { BackupService(get()) }
    single { ItemService(get(), get()) }
    single { TypeDefinitionService(get<AsterDatabase>().typeDefinitionDao(), get<AsterDatabase>().enumDefinitionDao()) }
    single { EnumDefinitionService(get<AsterDatabase>().enumDefinitionDao()) }
    single { PreferenceService(get<AsterDatabase>().preferenceDao()) }
}
