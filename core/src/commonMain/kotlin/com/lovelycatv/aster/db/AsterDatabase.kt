package com.lovelycatv.aster.db

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import com.lovelycatv.aster.db.dao.EnumDefinitionDao
import com.lovelycatv.aster.db.dao.ItemDao
import com.lovelycatv.aster.db.dao.ItemFieldDao
import com.lovelycatv.aster.db.dao.PreferenceDao
import com.lovelycatv.aster.db.dao.TypeDefinitionDao
import com.lovelycatv.aster.db.dao.VaultDao
import com.lovelycatv.aster.db.entity.EnumDefinitionEntity
import com.lovelycatv.aster.db.entity.ItemEntity
import com.lovelycatv.aster.db.entity.ItemFieldEntity
import com.lovelycatv.aster.db.entity.PreferenceEntity
import com.lovelycatv.aster.db.entity.TypeDefinitionEntity
import com.lovelycatv.aster.db.entity.VaultEntity

@Database(
    entities = [
        VaultEntity::class,
        ItemEntity::class,
        ItemFieldEntity::class,
        TypeDefinitionEntity::class,
        EnumDefinitionEntity::class,
        PreferenceEntity::class,
    ],
    version = 4,
    exportSchema = false,
)
@ConstructedBy(AsterDatabaseConstructor::class)
abstract class AsterDatabase : RoomDatabase() {
    abstract fun vaultDao(): VaultDao

    abstract fun itemDao(): ItemDao

    abstract fun itemFieldDao(): ItemFieldDao

    abstract fun typeDefinitionDao(): TypeDefinitionDao

    abstract fun enumDefinitionDao(): EnumDefinitionDao

    abstract fun preferenceDao(): PreferenceDao
}
