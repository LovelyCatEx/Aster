package com.lovelycatv.aster.db

import androidx.room.Room
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask
import platform.Foundation.NSSearchPathForDirectoriesInDomains

@OptIn(ExperimentalForeignApi::class)
internal fun createAsterDatabase(): AsterDatabase {
    val directory = NSSearchPathForDirectoriesInDomains(
        NSApplicationSupportDirectory,
        NSUserDomainMask,
        true,
    ).first() as String
    NSFileManager.defaultManager.createDirectoryAtPath(
        path = directory,
        withIntermediateDirectories = true,
        attributes = null,
        error = null,
    )
    return buildDatabase(
        Room.databaseBuilder<AsterDatabase>(
            name = "$directory/$DATABASE_NAME"
        )
    )
}
