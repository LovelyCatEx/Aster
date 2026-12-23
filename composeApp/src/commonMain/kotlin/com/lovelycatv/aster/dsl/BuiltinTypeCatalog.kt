package com.lovelycatv.aster.dsl

import com.lovelycatv.aster.resources.Res

object BuiltinTypeCatalog {
    const val NAMESPACE_PREFIX = "aster."

    val definitions: Map<String, String> = mapOf(
        BuiltinTypeIds.LOGIN to "files/schema/login.aster",
        BuiltinTypeIds.TOTP to "files/schema/totp.aster",
        BuiltinTypeIds.BANK_CARD to "files/schema/bank_card.aster",
        BuiltinTypeIds.NOTE to "files/schema/note.aster",
        BuiltinTypeIds.IDENTITY to "files/schema/identity.aster",
    )

    val enumDefinitions: Map<String, String> = mapOf(
        "CARD_NETWORK" to "files/schema/card_network.aster",
    )

    suspend fun read(typeId: String): String {
        val path = definitions[typeId] ?: error("内置类型不存在: $typeId")
        return Res.readBytes(path).decodeToString()
    }

    suspend fun readAll(): Map<String, String> =
        definitions.mapValues { (_, path) -> Res.readBytes(path).decodeToString() }

    suspend fun readAllEnums(): Map<String, String> =
        enumDefinitions.mapValues { (_, path) -> Res.readBytes(path).decodeToString() }
}
