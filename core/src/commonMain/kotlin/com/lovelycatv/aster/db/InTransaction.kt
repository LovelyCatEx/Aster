package com.lovelycatv.aster.db

import androidx.room.Transactor
import androidx.room.useWriterConnection

/** 在单一事务中执行 [block]，其中各表的写入整体提交，抛出异常时整体回滚。 */
internal suspend fun <R> inTransaction(database: AsterDatabase, block: suspend () -> R): R =
    database.useWriterConnection { transactor ->
        transactor.withTransaction(Transactor.SQLiteTransactionType.IMMEDIATE) { block() }
    }
