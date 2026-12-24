package com.lovelycatv.aster.dsl

/** 内部类型：以 `_` 开头的类型由应用逻辑解释，不对应 `.aster` 定义，不能被条目编辑器打开。 */
object InternalTypeIds {
    // 内部类型标识的前缀
    const val PREFIX = "_"

    // 文件夹条目使用的类型标识
    const val DIRECTORY = "_directory"

    /** 判断类型标识是否为内部类型。 */
    fun isInternal(typeId: String): Boolean = typeId.startsWith(PREFIX)
}
