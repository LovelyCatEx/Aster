package com.lovelycatv.aster.db

import kotlinx.coroutines.CoroutineDispatcher

// 原生平台不提供 Dispatchers.IO
internal expect val databaseQueryDispatcher: CoroutineDispatcher
