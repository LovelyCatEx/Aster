package com.lovelycatv.aster.ui.page.main

import com.lovelycatv.aster.dsl.InternalTypeIds
import kotlin.test.Test
import kotlin.test.assertEquals

class FolderSubtreeTest {
    private fun folder(id: Long, parentId: Long) = VaultItemUi(
        id = id,
        title = "folder-$id",
        subtitle = "",
        typeId = InternalTypeIds.DIRECTORY,
        folderId = parentId,
    )

    @Test
    fun collectsDescendantsAndTerminatesOnFolderCycle() {
        // 1 与 4 互为上下级构成环，遍历不能无限展开
        val items = listOf(
            folder(id = 1L, parentId = 4L),
            folder(id = 2L, parentId = 1L),
            folder(id = 3L, parentId = 2L),
            folder(id = 4L, parentId = 3L),
        )

        assertEquals(setOf(1L, 2L, 3L, 4L), folderSubtreeIds(1L, items))
        assertEquals(setOf(3L, 4L, 1L, 2L), folderSubtreeIds(3L, items))
    }
}
