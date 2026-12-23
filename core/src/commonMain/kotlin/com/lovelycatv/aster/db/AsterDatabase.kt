package com.lovelycatv.aster.db

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.lovelycatv.aster.db.dao.EnumDefinitionDao
import com.lovelycatv.aster.db.dao.ItemDao
import com.lovelycatv.aster.db.dao.ItemFieldDao
import com.lovelycatv.aster.db.dao.PreferenceDao
import com.lovelycatv.aster.db.dao.TypeDefinitionDao
import com.lovelycatv.aster.db.dao.VaultDao
import com.lovelycatv.aster.db.dao.VaultKeyDao
import com.lovelycatv.aster.db.entity.EnumDefinitionEntity
import com.lovelycatv.aster.db.entity.ItemEntity
import com.lovelycatv.aster.db.entity.ItemFieldEntity
import com.lovelycatv.aster.db.entity.PreferenceEntity
import com.lovelycatv.aster.db.entity.TypeDefinitionEntity
import com.lovelycatv.aster.db.entity.VaultEntity
import com.lovelycatv.aster.db.entity.VaultKeyEntity
import com.lovelycatv.aster.db.entity.VaultKeyWrapperTypeConverter

@Database(
    entities = [
        VaultEntity::class,
        ItemEntity::class,
        ItemFieldEntity::class,
        TypeDefinitionEntity::class,
        EnumDefinitionEntity::class,
        PreferenceEntity::class,
        VaultKeyEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
@TypeConverters(VaultKeyWrapperTypeConverter::class)
@ConstructedBy(AsterDatabaseConstructor::class)
abstract class AsterDatabase : RoomDatabase() {
    abstract fun vaultDao(): VaultDao

    abstract fun itemDao(): ItemDao

    abstract fun itemFieldDao(): ItemFieldDao

    abstract fun typeDefinitionDao(): TypeDefinitionDao

    abstract fun enumDefinitionDao(): EnumDefinitionDao

    abstract fun preferenceDao(): PreferenceDao

    abstract fun vaultKeyDao(): VaultKeyDao
}
