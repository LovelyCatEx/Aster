package com.lovelycatv.aster.db.entity

import androidx.room.TypeConverter

/** 密钥包装类型与数据库文本的转换器。 */
class VaultKeyWrapperTypeConverter {
    @TypeConverter
    fun toWrapperTypeName(type: VaultKeyWrapperType): String = type.name

    @TypeConverter
    fun toWrapperType(name: String): VaultKeyWrapperType = VaultKeyWrapperType.valueOf(name)
}
