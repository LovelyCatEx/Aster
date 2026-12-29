package com.lovelycatv.aster.db

import androidx.room.execSQL
import androidx.room.useWriterConnection

/** 测试用中止触发器：命中 [condition] 的写入以 SQLITE_ABORT 失败，用于验证多表写入的事务回滚。 */
internal object AbortTrigger {
    /** 在 [table] 插入前检查 [condition]（新行以 NEW. 引用），命中即中止。 */
    suspend fun onInsert(database: AsterDatabase, table: String, condition: String) =
        create(database, name = "abort_insert_$table", clause = "BEFORE INSERT ON $table WHEN $condition")

    /** 在 [table] 删除前检查 [condition]（被删行以 OLD. 引用），命中即中止。 */
    suspend fun onDelete(database: AsterDatabase, table: String, condition: String) =
        create(database, name = "abort_delete_$table", clause = "BEFORE DELETE ON $table WHEN $condition")

    private suspend fun create(database: AsterDatabase, name: String, clause: String) {
        database.useWriterConnection { connection ->
            connection.execSQL("CREATE TRIGGER $name $clause BEGIN SELECT RAISE(ABORT, 'test abort'); END")
        }
    }
}
