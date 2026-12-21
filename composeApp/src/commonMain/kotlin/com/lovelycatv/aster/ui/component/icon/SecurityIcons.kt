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

@Composable
fun ShieldIcon(
    iconSize: Dp,
    tint: Color,
    modifier: Modifier = Modifier,
    checked: Boolean = false,
) {
    IconCanvas(iconSize, modifier) { u ->
        val s = iconStroke(u, 1.8f)
        val shield = Path().apply {
            moveTo(12f * u, 3f * u)
            lineTo(19.5f * u, 6f * u)
            lineTo(19.5f * u, 11f * u)
            cubicTo(19.5f * u, 16f * u, 16f * u, 19.5f * u, 12f * u, 21f * u)
            cubicTo(8f * u, 19.5f * u, 4.5f * u, 16f * u, 4.5f * u, 11f * u)
            lineTo(4.5f * u, 6f * u)
            close()
        }
        drawPath(shield, tint, style = s)
        if (checked) {
            drawLine(tint, Offset(8.5f * u, 12f * u), Offset(11f * u, 14.5f * u), s.width, StrokeCap.Round)
            drawLine(tint, Offset(11f * u, 14.5f * u), Offset(15.5f * u, 9.5f * u), s.width, StrokeCap.Round)
        }
    }
}

@Composable
fun LockIcon(iconSize: Dp, tint: Color, modifier: Modifier = Modifier) {
    IconCanvas(iconSize, modifier) { u ->
        val s = iconStroke(u, 1.8f)
        drawRoundRect(
            color = tint,
            topLeft = Offset(5.5f * u, 10.5f * u),
            size = Size(13f * u, 9.5f * u),
            cornerRadius = CornerRadius(2f * u, 2f * u),
            style = s,
        )
        drawArc(
            color = tint,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(8f * u, 4.5f * u),
            size = Size(8f * u, 8f * u),
            style = s,
        )
        drawLine(tint, Offset(8f * u, 8.5f * u), Offset(8f * u, 10.5f * u), s.width, StrokeCap.Round)
        drawLine(tint, Offset(16f * u, 8.5f * u), Offset(16f * u, 10.5f * u), s.width, StrokeCap.Round)
    }
}

@Composable
fun KeyIcon(iconSize: Dp, tint: Color, modifier: Modifier = Modifier) {
    IconCanvas(iconSize, modifier) { u ->
        val s = iconStroke(u, 1.8f)
        drawCircle(color = tint, radius = 4f * u, center = Offset(8.5f * u, 12f * u), style = s)
        drawLine(tint, Offset(12.5f * u, 12f * u), Offset(20f * u, 12f * u), s.width, StrokeCap.Round)
        drawLine(tint, Offset(17f * u, 12f * u), Offset(17f * u, 15f * u), s.width, StrokeCap.Round)
        drawLine(tint, Offset(20f * u, 12f * u), Offset(20f * u, 14.5f * u), s.width, StrokeCap.Round)
    }
}

@Preview
@Composable
private fun SecurityIconsPreview() {
    AsterTheme {
        val tint = MaterialTheme.colorScheme.onSurface
        Row(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surface)
                .padding(AsterSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AsterSpacing.md),
        ) {
            ShieldIcon(iconSize = AsterSizes.lg, tint = tint, checked = true)
            LockIcon(iconSize = AsterSizes.lg, tint = tint)
            KeyIcon(iconSize = AsterSizes.lg, tint = tint)
        }
    }
}
