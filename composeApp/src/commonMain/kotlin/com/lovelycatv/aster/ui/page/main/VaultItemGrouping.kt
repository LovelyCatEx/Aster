package com.lovelycatv.aster.ui.page.main

import com.lovelycatv.aster.dsl.InternalTypeIds

/**
 * 条目分组：一组同级条目与组标题，标题为空时不渲染标题行。
 *
 * @property folderId 组内条目所属的文件夹标识，0 表示顶层
 * @property title 组标题，取所属文件夹由外向内的完整路径，顶层为空字符串
 * @property items 组内条目，保持传入顺序
 */
internal data class VaultItemGroup(
    // 所属文件夹标识，0 表示顶层
    val folderId: Long,
    // 组标题，取所属文件夹的完整路径，顶层为空字符串
    val title: String,
    // 组内条目，保持传入顺序
    val items: List<VaultItemUi>,
)

/**
 * 条目分组：把条目整理成带路径标题的分组列表，供通用分组列表渲染。
 */
internal object VaultItemGrouping {
    /**
     * 路径展平分组：条目按所属文件夹分组，组间由外向内排列，无路径的条目排在首位。
     *
     * @param allItems 当前库的全部条目，提供文件夹层级与排序
     * @param items 待展示的条目，组内顺序与传入顺序一致
     */
    fun byFolderPath(allItems: List<VaultItemUi>, items: List<VaultItemUi>): List<VaultItemGroup> {
        // 1. 建立文件夹索引，同深度分组按传入顺序排列
        val folders = allItems.filter { item -> item.typeId == InternalTypeIds.DIRECTORY }
        val foldersById = folders.associateBy { folder -> folder.id }
        val folderIndex = folders.withIndex().associate { (index, folder) -> folder.id to index }

        // 2. 自所属文件夹逐级向上收集标题，得到由外向内的路径；上级缺失时截断
        fun pathTitles(folderId: Long): List<String> {
            val titles = ArrayDeque<String>()
            var cursor = foldersById[folderId]
            var remaining = foldersById.size
            while (cursor != null && remaining-- > 0) {
                titles.addFirst(cursor.title)
                cursor = foldersById[cursor.folderId]
            }
            return titles.toList()
        }

        // 3. 按所属文件夹分组，组内保持传入顺序
        val itemsByFolder = items.groupBy { item -> item.folderId }

        // 4. 组间按路径深度由外向内排列，同深度按文件夹的传入顺序
        return itemsByFolder
            .map { (folderId, groupItems) -> folderId to pathTitles(folderId) }
            .sortedWith(
                compareBy(
                    { (_, path) -> path.size },
                    { (folderId, _) -> folderIndex[folderId] ?: -1 },
                ),
            )
            .map { (folderId, path) ->
                VaultItemGroup(
                    folderId = folderId,
                    title = path.joinToString("/"),
                    items = itemsByFolder.getValue(folderId),
                )
            }
    }
}
