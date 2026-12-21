package com.lovelycatv.aster.db

import androidx.room.Room
import java.nio.file.Files
import java.nio.file.Path

internal fun createAsterDatabase(): AsterDatabase {
    val directory = Path.of(System.getProperty("user.home"), ".aster")
    Files.createDirectories(directory)
    return buildDatabase(
        Room.databaseBuilder<AsterDatabase>(
            name = directory.resolve(DATABASE_NAME).toString()
        )
    )
}
