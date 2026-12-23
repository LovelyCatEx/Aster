package com.lovelycatv.aster.db

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask

// 主应用与自动填充扩展共享的 App Group 容器，标识与两端 entitlements 一致
object AppGroupContainer {
    const val IDENTIFIER = "group.com.lovelycatv.aster"

    @OptIn(ExperimentalForeignApi::class)
    fun prepareDatabaseDirectory(): String {
        val fileManager = NSFileManager.defaultManager
        val directory = sharedDirectoryPath() ?: legacyDirectoryPath()
        fileManager.createDirectoryAtPath(
            path = directory,
            withIntermediateDirectories = true,
            attributes = null,
            error = null,
        )
        migrateLegacyDatabase(fileManager, directory)
        return directory
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun sharedDirectoryPath(): String? =
        NSFileManager.defaultManager
            .containerURLForSecurityApplicationGroupIdentifier(IDENTIFIER)
            ?.path

    @OptIn(ExperimentalForeignApi::class)
    private fun legacyDirectoryPath(): String =
        NSSearchPathForDirectoriesInDomains(NSApplicationSupportDirectory, NSUserDomainMask, true)
            .first() as String

    // 旧版数据库位于应用私有目录，首次启动迁入 App Group 容器供扩展读取
    @OptIn(ExperimentalForeignApi::class)
    private fun migrateLegacyDatabase(fileManager: NSFileManager, targetDirectory: String) {
        val legacyDirectory = legacyDirectoryPath()
        if (legacyDirectory == targetDirectory) return
        val targetPath = "$targetDirectory/$DATABASE_NAME"
        if (fileManager.fileExistsAtPath(targetPath)) return
        val legacyPath = "$legacyDirectory/$DATABASE_NAME"
        if (!fileManager.fileExistsAtPath(legacyPath)) return
        listOf("", "-wal", "-shm").forEach { suffix ->
            val source = legacyPath + suffix
            if (fileManager.fileExistsAtPath(source)) {
                fileManager.moveItemAtPath(source, toPath = targetPath + suffix, error = null)
            }
        }
    }
}
