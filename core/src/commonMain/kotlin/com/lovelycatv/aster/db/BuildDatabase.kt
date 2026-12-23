package com.lovelycatv.aster.db

import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver

internal fun buildDatabase(builder: RoomDatabase.Builder<AsterDatabase>): AsterDatabase =
    builder
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(databaseQueryDispatcher)
        .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
        .build()
