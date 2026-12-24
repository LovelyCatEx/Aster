package com.lovelycatv.aster.ui.page.main

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
internal data object MainHomeRoute : NavKey

@Serializable
internal data class DetailRoute(val itemId: Long) : NavKey

@Serializable
internal data class EditorRoute(val typeId: String, val itemId: Long? = null) : NavKey
