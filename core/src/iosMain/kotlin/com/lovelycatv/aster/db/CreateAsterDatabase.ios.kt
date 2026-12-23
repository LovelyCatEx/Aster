package com.lovelycatv.aster.db

import androidx.room.Room

fun createAsterDatabase(): AsterDatabase {
    val directory = AppGroupContainer.prepareDatabaseDirectory()
    return buildDatabase(
        Room.databaseBuilder<AsterDatabase>(
            name = "$directory/$DATABASE_NAME"
        )
    )
}
