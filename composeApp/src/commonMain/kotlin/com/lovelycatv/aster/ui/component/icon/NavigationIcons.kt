package com.lovelycatv.aster.ui.component.icon

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.lovelycatv.aster.ui.theme.AsterSizes
import com.lovelycatv.aster.ui.theme.AsterSpacing
import com.lovelycatv.aster.ui.theme.AsterTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun NavVaultIcon(iconSize: Dp, tint: Color, modifier: Modifier = Modifier) {
    IconCanvas(iconSize, modifier) { u ->
        val s = iconStroke(u, 1.7f)
        drawRoundRect(
            color = tint,
            topLeft = Offset(4f * u, 5f * u),
            size = Size(16f * u, 14f * u),
            cornerRadius = CornerRadius(3f * u, 3f * u),
            style = s,
        )
        drawCircle(color = tint, radius = 2.5f * u, center = Offset(10.5f * u, 12f * u), style = s)
        drawLine(tint, Offset(13f * u, 12f * u), Offset(16.5f * u, 12f * u), s.width, StrokeCap.Round)
    }
}

@Composable
fun NavFavoritesIcon(iconSize: Dp, tint: Color, modifier: Modifier = Modifier) {
    IconCanvas(iconSize, modifier) { u ->
        val s = iconStroke(u, 1.7f)
        val cx = 12f * u
        val cy = 12.5f * u
        val star = Path()
        for (i in 0 until 10) {
            val radius = if (i % 2 == 0) 8.5f * u else 3.8f * u
            val angle = PI / 2.0 * 3.0 + PI * i / 5.0
            val x = cx + radius * cos(angle).toFloat()
            val y = cy + radius * sin(angle).toFloat()
            if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
        }
        star.close()
        drawPath(star, tint, style = s)
    }
}

@Composable
fun NavSettingsIcon(iconSize: Dp, tint: Color, modifier: Modifier = Modifier) {
    IconCanvas(iconSize, modifier) { u ->
        val s = iconStroke(u, 1.7f)
        val center = Offset(12f * u, 12f * u)
        drawCircle(color = tint, radius = 2.6f * u, center = center, style = s)
        for (i in 0 until 8) {
            val angle = PI * i / 4.0
            val inner = Offset(
                center.x + 5.6f * u * cos(angle).toFloat(),
                center.y + 5.6f * u * sin(angle).toFloat(),
            )
            val outer = Offset(
                center.x + 8.2f * u * cos(angle).toFloat(),
                center.y + 8.2f * u * sin(angle).toFloat(),
            )
            drawLine(tint, inner, outer, s.width, StrokeCap.Round)
        }
    }
}

@Preview
@Composable
private fun NavigationIconsPreview() {
    AsterTheme {
        val tint = MaterialTheme.colorScheme.onSurface
        Row(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surface)
                .padding(AsterSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AsterSpacing.md),
        ) {
            NavVaultIcon(iconSize = AsterSizes.lg, tint = tint)
            NavFavoritesIcon(iconSize = AsterSizes.lg, tint = tint)
            NavSettingsIcon(iconSize = AsterSizes.lg, tint = tint)
        }
    }
}
