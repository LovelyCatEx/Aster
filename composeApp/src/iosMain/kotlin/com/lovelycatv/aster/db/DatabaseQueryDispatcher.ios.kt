package com.lovelycatv.aster.db

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

internal actual val databaseQueryDispatcher: CoroutineDispatcher = Dispatchers.Default
