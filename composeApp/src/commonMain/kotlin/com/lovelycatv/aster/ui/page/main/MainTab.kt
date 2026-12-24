package com.lovelycatv.aster.ui.page.main

import androidx.compose.runtime.Composable
import com.lovelycatv.aster.dsl.BuiltinTypeIds
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.vault_tab_authenticator
import com.lovelycatv.aster.resources.vault_tab_card
import com.lovelycatv.aster.resources.vault_tab_generator
import com.lovelycatv.aster.resources.vault_tab_note
import com.lovelycatv.aster.resources.vault_tab_settings
import com.lovelycatv.aster.resources.vault_tab_tray
import com.lovelycatv.aster.resources.vault_tab_vault
import org.jetbrains.compose.resources.stringResource

// 主界面底部栏的页面标识，AUTHENTICATOR、CARD、NOTE 携带各自的条目类型
internal enum class MainTab(val typeId: String? = null) {
    VAULT,
    AUTHENTICATOR(BuiltinTypeIds.TOTP),
    CARD(BuiltinTypeIds.BANK_CARD),
    NOTE(BuiltinTypeIds.NOTE),
    TRAY,
    GENERATOR,
    SETTINGS,
}

// 底部栏的 tab 组成：平铺展示全部 tab，或把多余 tab 收进收纳箱后固定展示五项
internal object MainTabs {
    // 收纳箱收纳的 tab，顺序与平铺时的排列一致
    val trayTabs = listOf(MainTab.CARD, MainTab.NOTE)

    // 底部栏固定项，收纳箱固定第三位
    private val fixedTabs = listOf(
        MainTab.VAULT,
        MainTab.AUTHENTICATOR,
        MainTab.TRAY,
        MainTab.GENERATOR,
        MainTab.SETTINGS,
    )

    fun of(trayMode: String): List<MainTab> =
        if (trayMode == BottomBarConfig.TRAY_BOX) {
            fixedTabs
        } else {
            listOf(
                MainTab.VAULT,
                MainTab.AUTHENTICATOR,
                MainTab.CARD,
                MainTab.NOTE,
                MainTab.GENERATOR,
                MainTab.SETTINGS,
            )
        }
}

// tab 的界面文案，库页的顶栏标题另取当前库名
@Composable
internal fun mainTabLabel(tab: MainTab): String = when (tab) {
    MainTab.VAULT -> stringResource(Res.string.vault_tab_vault)
    MainTab.AUTHENTICATOR -> stringResource(Res.string.vault_tab_authenticator)
    MainTab.CARD -> stringResource(Res.string.vault_tab_card)
    MainTab.NOTE -> stringResource(Res.string.vault_tab_note)
    MainTab.TRAY -> stringResource(Res.string.vault_tab_tray)
    MainTab.GENERATOR -> stringResource(Res.string.vault_tab_generator)
    MainTab.SETTINGS -> stringResource(Res.string.vault_tab_settings)
}
