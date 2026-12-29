package com.lovelycatv.aster.ui.page.main.settings

import com.lovelycatv.aster.backup.BackupImportResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull

class BackupNoticeTest {
    @Test
    fun exportNoticesFoldFailuresIntoExportFailed() = runBlocking {
        assertEquals(
            BackupNotice.Exported("aster-backup-1.asterbackup"),
            runExportNotice { "aster-backup-1.asterbackup" },
        )
        assertEquals(BackupNotice.ExportFailed, runExportNotice { null })
        assertEquals(BackupNotice.ExportFailed, runExportNotice { error("disk full") })
    }

    @Test
    fun importNoticesReportServiceResult() = runBlocking {
        val success = BackupImportResult.Success(vaultNames = listOf("Personal", "Work"), itemCount = 5)
        assertEquals(
            BackupNotice.Imported(vaultCount = 2, itemCount = 5),
            runImportNotice(pick = { "content" }, import = { success }),
        )
        assertEquals(
            BackupNotice.ImportFailed(BackupImportResult.InvalidFile),
            runImportNotice(pick = { "content" }, import = { BackupImportResult.InvalidFile }),
        )
    }

    @Test
    fun importNoticesStayEmptyWhenUserCancelsPicking() = runBlocking {
        var imported = false
        val notice = runImportNotice(
            pick = { null },
            import = {
                imported = true
                BackupImportResult.EmptyBackup
            },
        )
        assertNull(notice)
        assertFalse(imported)
    }

    @Test
    fun importNoticesFoldFailuresIntoImportFailedWithoutReason() = runBlocking {
        assertEquals(
            BackupNotice.ImportFailed(result = null),
            runImportNotice(pick = { "content" }, import = { error("database busy") }),
        )
        assertEquals(
            BackupNotice.ImportFailed(result = null),
            runImportNotice(pick = { error("permission denied") }, import = { BackupImportResult.EmptyBackup }),
        )
    }

    @Test
    fun backupNoticesRethrowCoroutineCancellation(): Unit = runBlocking {
        assertFailsWith<CancellationException> {
            runExportNotice { throw CancellationException("cancelled") }
        }
        assertFailsWith<CancellationException> {
            runImportNotice(
                pick = { "content" },
                import = { throw CancellationException("cancelled") },
            )
        }
    }
}
