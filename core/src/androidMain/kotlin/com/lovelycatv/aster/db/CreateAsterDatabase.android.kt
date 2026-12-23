package com.lovelycatv.aster.db

import android.content.Context
import androidx.room.Room

fun createAsterDatabase(context: Context): AsterDatabase {
    val databaseFile = context.getDatabasePath(DATABASE_NAME)
    databaseFile.parentFile?.mkdirs()
    return buildDatabase(
        Room.databaseBuilder<AsterDatabase>(
            context = context,
            name = databaseFile.absolutePath,
        )
    )
}
