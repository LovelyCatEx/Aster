package com.lovelycatv.aster.db

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

internal val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `preference` (`item_key` TEXT NOT NULL, `item_value` TEXT NOT NULL, PRIMARY KEY(`item_key`))"
        )
    }
}
