package com.lovelycatv.aster.db

import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.lovelycatv.aster.db.migration.AddItemSortOrder

internal fun buildDatabase(builder: RoomDatabase.Builder<AsterDatabase>): AsterDatabase =
    builder
        .setDriver(BundledSQLiteDriver())
        .addMigrations(AddItemSortOrder)
        .setQueryCoroutineContext(databaseQueryDispatcher)
        .build()
