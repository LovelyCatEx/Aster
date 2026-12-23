package com.lovelycatv.aster.db

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

internal val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "ALTER TABLE `item` ADD COLUMN `favorite` INTEGER NOT NULL DEFAULT 0"
        )
    }
}
