package com.lovelycatv.aster.ui.page.main

import com.lovelycatv.aster.dsl.BuiltinTypeIds
import com.lovelycatv.aster.dsl.InternalTypeIds
import kotlin.test.Test
import kotlin.test.assertEquals

class VaultItemGroupingTest {
    private fun folder(id: Long, title: String, parentId: Long) = VaultItemUi(
        id = id,
        title = title,
        subtitle = "",
        typeId = InternalTypeIds.DIRECTORY,
        folderId = parentId,
    )

    private fun item(id: Long, title: String, folderId: Long) = VaultItemUi(
        id = id,
        title = title,
        subtitle = "",
        typeId = BuiltinTypeIds.NOTE,
        folderId = folderId,
    )

    @Test
    fun groupsItemsByFolderPathFromOutsideIn() {
        val folders = listOf(
            folder(id = 1L, title = "a", parentId = 0L),
            folder(id = 2L, title = "b", parentId = 1L),
            folder(id = 3L, title = "c", parentId = 2L),
            folder(id = 4L, title = "d", parentId = 3L),
        )
        val items = listOf(
            item(id = 11L, title = "ITEM5", folderId = 0L),
            item(id = 12L, title = "ITEM4", folderId = 1L),
            item(id = 13L, title = "ITEM3", folderId = 2L),
            item(id = 14L, title = "ITEM2", folderId = 3L),
            item(id = 15L, title = "ITEM1", folderId = 4L),
        )

        val groups = VaultItemGrouping.byFolderPath(folders + items, items)

        assertEquals(
            listOf("", "a", "a/b", "a/b/c", "a/b/c/d"),
            groups.map { group -> group.title },
        )
        assertEquals(
            listOf(listOf("ITEM5"), listOf("ITEM4"), listOf("ITEM3"), listOf("ITEM2"), listOf("ITEM1")),
            groups.map { group -> group.items.map { it.title } },
        )
    }

    @Test
    fun skipsFoldersWithoutMatchingItemsAndKeepsSiblingOrder() {
        val folders = listOf(
            folder(id = 1L, title = "first", parentId = 0L),
            folder(id = 2L, title = "empty", parentId = 0L),
            folder(id = 3L, title = "second", parentId = 0L),
        )
        val items = listOf(
            item(id = 11L, title = "B", folderId = 3L),
            item(id = 12L, title = "A", folderId = 1L),
        )

        val groups = VaultItemGrouping.byFolderPath(folders + items, items)

        assertEquals(listOf("first", "second"), groups.map { group -> group.title })
        assertEquals(listOf(listOf("A"), listOf("B")), groups.map { group -> group.items.map { it.title } })
    }

    @Test
    fun treatsItemsOfMissingFolderAsTopLevel() {
        val items = listOf(
            item(id = 11L, title = "A", folderId = 1L),
            item(id = 12L, title = "B", folderId = 0L),
        )

        val groups = VaultItemGrouping.byFolderPath(items, items)

        assertEquals(listOf("", ""), groups.map { group -> group.title })
        assertEquals(listOf(listOf("A"), listOf("B")), groups.map { group -> group.items.map { it.title } })
    }
}
