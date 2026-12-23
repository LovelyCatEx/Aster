package com.lovelycatv.aster.db

import androidx.room.RoomDatabaseConstructor

// 各平台的实际实现由 Room 编译器生成
@Suppress("NO_ACTUAL_FOR_EXPECT")
expect object AsterDatabaseConstructor : RoomDatabaseConstructor<AsterDatabase> {
    override fun initialize(): AsterDatabase
}
