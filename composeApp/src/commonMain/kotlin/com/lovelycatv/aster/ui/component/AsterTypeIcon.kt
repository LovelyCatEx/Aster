package com.lovelycatv.aster.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.ui.component.icon.CardIcon
import com.lovelycatv.aster.ui.component.icon.ClockIcon
import com.lovelycatv.aster.ui.component.icon.DocumentIcon
import com.lovelycatv.aster.ui.component.icon.FolderIcon
import com.lovelycatv.aster.ui.component.icon.KeyIcon
import com.lovelycatv.aster.ui.component.icon.LockIcon
import com.lovelycatv.aster.ui.component.icon.NavFavoritesIcon
import com.lovelycatv.aster.ui.component.icon.NavSettingsIcon
import com.lovelycatv.aster.ui.component.icon.NavVaultIcon
import com.lovelycatv.aster.ui.component.icon.PersonIcon
import com.lovelycatv.aster.ui.component.icon.ShieldIcon
import com.lovelycatv.aster.ui.component.icon.StarIcon

// 类型图标预设库：把定义文件里的名称映射到自绘图标，无法识别时回退到钥匙
@Composable
fun AsterTypeIcon(
    name: String?,
    tint: Color,
    modifier: Modifier = Modifier,
    iconSize: Dp = 24.dp,
) {
    when (name) {
        "key" -> KeyIcon(iconSize = iconSize, tint = tint, modifier = modifier)
        "card" -> CardIcon(iconSize = iconSize, tint = tint, modifier = modifier)
        "shield" -> ShieldIcon(iconSize = iconSize, tint = tint, modifier = modifier)
        "note" -> DocumentIcon(iconSize = iconSize, tint = tint, modifier = modifier)
        "folder" -> FolderIcon(iconSize = iconSize, tint = tint, modifier = modifier)
        "identity" -> PersonIcon(iconSize = iconSize, tint = tint, modifier = modifier)
        "lock" -> LockIcon(iconSize = iconSize, tint = tint, modifier = modifier)
        "vault" -> NavVaultIcon(iconSize = iconSize, tint = tint, modifier = modifier)
        "clock" -> ClockIcon(iconSize = iconSize, tint = tint, modifier = modifier)
        "favorites" -> NavFavoritesIcon(iconSize = iconSize, tint = tint, modifier = modifier)
        "settings" -> NavSettingsIcon(iconSize = iconSize, tint = tint, modifier = modifier)
        "star" -> StarIcon(iconSize = iconSize, tint = tint, filled = false, modifier = modifier)
        else -> KeyIcon(iconSize = iconSize, tint = tint, modifier = modifier)
    }
}
