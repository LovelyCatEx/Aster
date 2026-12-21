package com.lovelycatv.aster.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

// 字号档位：12 辅助/标签/计数 / 14 正文/列表项/按钮 / 16 区块标题 / 22 页面标题 / 32 重点数字与大标题
object AsterFontSize {
    val xs = 12.sp
    val sm = 14.sp
    val md = 16.sp
    val lg = 22.sp
    val xl = 32.sp
}

// 行高档位：与字号档位一一对应
private object AsterLineHeight {
    val xs = 16.sp
    val sm = 20.sp
    val md = 22.sp
    val lg = 28.sp
    val xl = 40.sp
}

// 字重档位
object AsterFontWeight {
    val regular = FontWeight.Normal
    val medium = FontWeight.Medium
    val semiBold = FontWeight.SemiBold
}

// 字间距档位
object AsterLetterSpacing {
    val none = 0.sp
    val spaced = 0.0455.em
    val wide = 0.1333.em
}

object AsterTypography {
    fun style(
        size: TextUnit,
        weight: FontWeight = AsterFontWeight.regular,
        letterSpacing: TextUnit = AsterLetterSpacing.none,
    ): TextStyle = TextStyle(
        fontSize = size,
        lineHeight = lineHeightFor(size),
        fontWeight = weight,
        letterSpacing = letterSpacing,
    )

    private fun lineHeightFor(size: TextUnit): TextUnit = when (size) {
        AsterFontSize.xs -> AsterLineHeight.xs
        AsterFontSize.sm -> AsterLineHeight.sm
        AsterFontSize.md -> AsterLineHeight.md
        AsterFontSize.lg -> AsterLineHeight.lg
        AsterFontSize.xl -> AsterLineHeight.xl
        else -> 1.4.em
    }
}
