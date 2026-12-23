package com.lovelycatv.aster.db.service

import com.lovelycatv.aster.db.dao.PreferenceDao
import com.lovelycatv.aster.db.entity.PreferenceEntity

class PreferenceService(private val preferenceDao: PreferenceDao) {
    suspend fun getString(key: String): String? = preferenceDao.find(key)?.itemValue

    suspend fun putString(key: String, value: String) {
        preferenceDao.put(PreferenceEntity(itemKey = key, itemValue = value))
    }
}
