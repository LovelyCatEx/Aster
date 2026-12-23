package com.lovelycatv.aster.db.migration

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

// 条目表增加手动排序字段，存量条目取默认值并按原有更新时间顺序展示
internal object AddItemSortOrder : Migration(1, 2) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE item ADD COLUMN sort_order INTEGER NOT NULL DEFAULT 0")
    }
}
