package com.lovelycatv.aster.ui.component.icon

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.lovelycatv.aster.ui.theme.AsterSizes
import com.lovelycatv.aster.ui.theme.AsterSpacing
import com.lovelycatv.aster.ui.theme.AsterTheme

@Composable
fun CellularIcon(iconSize: Dp, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(iconSize)) {
        val w = size.minDimension / 18f
        val heights = listOf(4f, 7f, 10f, 13f)
        heights.forEachIndexed { index, h ->
            val x = (2f + index * 4f) * w
            drawRoundRect(
                color = tint,
                topLeft = Offset(x, (17f - h) * w),
                size = Size(2.8f * w, h * w),
                cornerRadius = CornerRadius(1.2f * w, 1.2f * w),
            )
        }
    }
}

@Composable
fun WifiIcon(iconSize: Dp, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(iconSize)) {
        val w = size.minDimension / 18f
        val centerX = 9f * w
        val centerY = 14.5f * w
        listOf(4.2f, 7.4f, 10.6f).forEach { radius ->
            drawArc(
                color = tint,
                startAngle = 225f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset(centerX - radius * w, centerY - radius * w),
                size = Size(radius * 2f * w, radius * 2f * w),
                style = Stroke(width = 1.6f * w, cap = StrokeCap.Round),
            )
        }
        drawCircle(color = tint, radius = 1.3f * w, center = Offset(centerX, centerY))
    }
}

@Composable
fun BatteryIcon(iconSize: Dp, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(iconSize)) {
        val w = size.minDimension / 25f
        drawRoundRect(
            color = tint,
            topLeft = Offset(2f * w, 7f * w),
            size = Size(18f * w, 11f * w),
            cornerRadius = CornerRadius(3f * w, 3f * w),
            style = Stroke(width = 1.4f * w),
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(4.2f * w, 9.2f * w),
            size = Size(10f * w, 6.6f * w),
            cornerRadius = CornerRadius(1.4f * w, 1.4f * w),
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(21.2f * w, 10.5f * w),
            size = Size(2f * w, 4f * w),
            cornerRadius = CornerRadius(1f * w, 1f * w),
        )
    }
}

@Preview
@Composable
private fun StatusBarIconsPreview() {
    AsterTheme {
        val tint = MaterialTheme.colorScheme.onSurface
        Row(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surface)
                .padding(AsterSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AsterSpacing.md),
        ) {
            CellularIcon(iconSize = AsterSizes.md, tint = tint)
            WifiIcon(iconSize = AsterSizes.md, tint = tint)
            BatteryIcon(iconSize = AsterSizes.lg, tint = tint)
        }
    }
}
