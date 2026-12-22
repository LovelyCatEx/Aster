package com.lovelycatv.aster.i18n

import kotlinx.coroutines.runBlocking
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ResolveSchemaTextTest {
    @BeforeTest
    fun preloadCatalogs() = runBlocking {
        I18nCatalogs.preload()
    }

    @Test
    fun resolvesFromCurrentLocale() {
        assertEquals("登录凭证", resolveSchemaText("{{schema.aster.login.name}}", "zh-cn"))
        assertEquals("Login", resolveSchemaText("{{schema.aster.login.name}}", "en"))
    }

    @Test
    fun fallsBackToDefaultLocale() {
        assertEquals("Login", resolveSchemaText("{{schema.aster.login.name}}", "ja"))
    }

    @Test
    fun normalizesLocaleTagCase() {
        assertEquals("登录凭证", resolveSchemaText("{{schema.aster.login.name}}", "ZH-CN"))
    }

    @Test
    fun returnsKeyWhenMissingFromEveryCatalog() {
        assertEquals("schema.demo.missing", resolveSchemaText("{{schema.demo.missing}}", "zh-cn"))
        assertEquals("schema.demo.missing", resolveSchemaText("{{schema.demo.missing}}", "ja"))
    }

    @Test
    fun keepsPlainTextUnchanged() {
        assertEquals("Visa", resolveSchemaText("Visa", "zh-cn"))
        assertEquals("登录凭证", resolveSchemaText("登录凭证", "en"))
    }
}
