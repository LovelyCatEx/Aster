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
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp

@Composable
fun AddIcon(iconSize: Dp, tint: Color, modifier: Modifier = Modifier) {
    IconCanvas(iconSize, modifier) { u ->
        val s = iconStroke(u, 2f)
        drawLine(tint, Offset(12f * u, 5f * u), Offset(12f * u, 19f * u), s.width, StrokeCap.Round)
        drawLine(tint, Offset(5f * u, 12f * u), Offset(19f * u, 12f * u), s.width, StrokeCap.Round)
    }
}

@Composable
fun SearchIcon(iconSize: Dp, tint: Color, modifier: Modifier = Modifier) {
    IconCanvas(iconSize, modifier) { u ->
        val s = iconStroke(u, 1.9f)
        drawCircle(color = tint, radius = 6f * u, center = Offset(10.5f * u, 10.5f * u), style = s)
        drawLine(tint, Offset(15f * u, 15f * u), Offset(19.5f * u, 19.5f * u), s.width, StrokeCap.Round)
    }
}

@Composable
fun FilterIcon(iconSize: Dp, tint: Color, modifier: Modifier = Modifier) {
    IconCanvas(iconSize, modifier) { u ->
        val s = iconStroke(u, 1.8f)
        val rows = listOf(7f to 9f, 12f to 15f, 17f to 8f)
        rows.forEach { (y, knobX) ->
            drawLine(tint, Offset(4f * u, y * u), Offset(20f * u, y * u), s.width, StrokeCap.Round)
            drawCircle(color = tint, radius = 2.2f * u, center = Offset(knobX * u, y * u))
        }
    }
}

@Composable
fun ChevronRightIcon(iconSize: Dp, tint: Color, modifier: Modifier = Modifier) {
    IconCanvas(iconSize, modifier) { u ->
        val s = iconStroke(u, 1.9f)
        drawLine(tint, Offset(9f * u, 5f * u), Offset(16f * u, 12f * u), s.width, StrokeCap.Round)
        drawLine(tint, Offset(16f * u, 12f * u), Offset(9f * u, 19f * u), s.width, StrokeCap.Round)
    }
}

@Composable
fun ChevronDownIcon(iconSize: Dp, tint: Color, modifier: Modifier = Modifier) {
    IconCanvas(iconSize, modifier) { u ->
        val s = iconStroke(u, 1.9f)
        drawLine(tint, Offset(5f * u, 9f * u), Offset(12f * u, 16f * u), s.width, StrokeCap.Round)
        drawLine(tint, Offset(12f * u, 16f * u), Offset(19f * u, 9f * u), s.width, StrokeCap.Round)
    }
}

@Composable
fun CopyIcon(iconSize: Dp, tint: Color, modifier: Modifier = Modifier) {
    IconCanvas(iconSize, modifier) { u ->
        val s = iconStroke(u, 1.8f)
        val back = Path().apply {
            moveTo(16f * u, 4f * u)
            lineTo(6f * u, 4f * u)
            quadraticTo(4f * u, 4f * u, 4f * u, 6f * u)
            lineTo(4f * u, 14f * u)
        }
        drawPath(back, tint, style = s)
        drawRoundRect(
            color = tint,
            topLeft = Offset(8f * u, 8f * u),
            size = Size(12f * u, 12f * u),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f * u, 2f * u),
            style = s,
        )
    }
}

@Composable
fun DocumentIcon(iconSize: Dp, tint: Color, modifier: Modifier = Modifier) {
    IconCanvas(iconSize, modifier) { u ->
        val s = iconStroke(u, 1.8f)
        val page = Path().apply {
            moveTo(13.5f * u, 4f * u)
            lineTo(7f * u, 4f * u)
            quadraticTo(5f * u, 4f * u, 5f * u, 6f * u)
            lineTo(5f * u, 18f * u)
            quadraticTo(5f * u, 20f * u, 7f * u, 20f * u)
            lineTo(17f * u, 20f * u)
            quadraticTo(19f * u, 20f * u, 19f * u, 18f * u)
            lineTo(19f * u, 9.5f * u)
            close()
        }
        drawPath(page, tint, style = s)
        drawLine(tint, Offset(13.5f * u, 4f * u), Offset(13.5f * u, 9.5f * u), s.width, StrokeCap.Round)
        drawLine(tint, Offset(13.5f * u, 9.5f * u), Offset(19f * u, 9.5f * u), s.width, StrokeCap.Round)
        drawLine(tint, Offset(8.5f * u, 13f * u), Offset(15.5f * u, 13f * u), s.width, StrokeCap.Round)
        drawLine(tint, Offset(8.5f * u, 16.5f * u), Offset(13f * u, 16.5f * u), s.width, StrokeCap.Round)
    }
}

@Composable
fun ClockIcon(iconSize: Dp, tint: Color, modifier: Modifier = Modifier) {
    IconCanvas(iconSize, modifier) { u ->
        val s = iconStroke(u, 1.8f)
        drawCircle(color = tint, radius = 8f * u, center = Offset(12f * u, 12f * u), style = s)
        drawLine(tint, Offset(12f * u, 7.5f * u), Offset(12f * u, 12f * u), s.width, StrokeCap.Round)
        drawLine(tint, Offset(12f * u, 12f * u), Offset(15.5f * u, 14f * u), s.width, StrokeCap.Round)
    }
}

@Composable
fun HiddenIcon(iconSize: Dp, tint: Color, modifier: Modifier = Modifier) {
    IconCanvas(iconSize, modifier) { u ->
        val s = iconStroke(u, 1.9f)
        val eye = Path().apply {
            moveTo(3f * u, 12f * u)
            cubicTo(6.5f * u, 6.5f * u, 17.5f * u, 6.5f * u, 21f * u, 12f * u)
            cubicTo(17.5f * u, 17.5f * u, 6.5f * u, 17.5f * u, 3f * u, 12f * u)
            close()
        }
        drawPath(eye, tint, style = s)
        drawLine(tint, Offset(4f * u, 4f * u), Offset(20f * u, 20f * u), s.width, StrokeCap.Round)
    }
}

@Composable
fun VisibleIcon(iconSize: Dp, tint: Color, modifier: Modifier = Modifier) {
    IconCanvas(iconSize, modifier) { u ->
        val s = iconStroke(u, 1.9f)
        val eye = Path().apply {
            moveTo(3f * u, 12f * u)
            cubicTo(6.5f * u, 6.5f * u, 17.5f * u, 6.5f * u, 21f * u, 12f * u)
            cubicTo(17.5f * u, 17.5f * u, 6.5f * u, 17.5f * u, 3f * u, 12f * u)
            close()
        }
        drawPath(eye, tint, style = s)
        drawCircle(color = tint, radius = 2.6f * u, center = Offset(12f * u, 12f * u), style = s)
    }
}

@Composable
fun CheckIcon(iconSize: Dp, tint: Color, modifier: Modifier = Modifier) {
    IconCanvas(iconSize, modifier) { u ->
        val s = iconStroke(u, 2f)
        drawLine(tint, Offset(5f * u, 12.5f * u), Offset(10f * u, 17.5f * u), s.width, StrokeCap.Round)
        drawLine(tint, Offset(10f * u, 17.5f * u), Offset(19f * u, 7f * u), s.width, StrokeCap.Round)
    }
}

@Composable
fun CloseIcon(iconSize: Dp, tint: Color, modifier: Modifier = Modifier) {
    IconCanvas(iconSize, modifier) { u ->
        val s = iconStroke(u, 2f)
        drawLine(tint, Offset(6f * u, 6f * u), Offset(18f * u, 18f * u), s.width, StrokeCap.Round)
        drawLine(tint, Offset(18f * u, 6f * u), Offset(6f * u, 18f * u), s.width, StrokeCap.Round)
    }
}

@Composable
fun RefreshIcon(iconSize: Dp, tint: Color, modifier: Modifier = Modifier) {
    IconCanvas(iconSize, modifier) { u ->
        val s = iconStroke(u, 1.8f)
        drawArc(
            color = tint,
            startAngle = 45f,
            sweepAngle = 280f,
            useCenter = false,
            topLeft = Offset(5f * u, 5f * u),
            size = Size(14f * u, 14f * u),
            style = s,
        )
        drawLine(tint, Offset(16.5f * u, 4.5f * u), Offset(19f * u, 8.5f * u), s.width, StrokeCap.Round)
        drawLine(tint, Offset(19f * u, 8.5f * u), Offset(14.5f * u, 9f * u), s.width, StrokeCap.Round)
    }
}

@Composable
fun PersonIcon(iconSize: Dp, tint: Color, modifier: Modifier = Modifier) {
    IconCanvas(iconSize, modifier) { u ->
        val s = iconStroke(u, 1.8f)
        drawCircle(color = tint, radius = 3.6f * u, center = Offset(12f * u, 8f * u), style = s)
        val shoulders = Path().apply {
            moveTo(4.5f * u, 20f * u)
            quadraticTo(5.5f * u, 14f * u, 12f * u, 14f * u)
            quadraticTo(18.5f * u, 14f * u, 19.5f * u, 20f * u)
        }
        drawPath(shoulders, tint, style = s)
    }
}

@Composable
fun StarIcon(iconSize: Dp, tint: Color, filled: Boolean, modifier: Modifier = Modifier) {
    IconCanvas(iconSize, modifier) { u ->
        val s = iconStroke(u, 1.8f)
        val star = Path().apply {
            moveTo(12f * u, 3.5f * u)
            lineTo(14.7f * u, 9.1f * u)
            lineTo(20.9f * u, 10f * u)
            lineTo(16.4f * u, 14.4f * u)
            lineTo(17.5f * u, 20.5f * u)
            lineTo(12f * u, 17.6f * u)
            lineTo(6.5f * u, 20.5f * u)
            lineTo(7.6f * u, 14.4f * u)
            lineTo(3.1f * u, 10f * u)
            lineTo(9.3f * u, 9.1f * u)
            close()
        }
        drawPath(star, tint, style = if (filled) Fill else s)
    }
}

@Composable
fun TrashIcon(iconSize: Dp, tint: Color, modifier: Modifier = Modifier) {
    IconCanvas(iconSize, modifier) { u ->
        val s = iconStroke(u, 1.8f)
        drawLine(tint, Offset(4f * u, 6.5f * u), Offset(20f * u, 6.5f * u), s.width, StrokeCap.Round)
        drawLine(tint, Offset(9.5f * u, 6.5f * u), Offset(9.5f * u, 4.5f * u), s.width, StrokeCap.Round)
        drawLine(tint, Offset(9.5f * u, 4.5f * u), Offset(14.5f * u, 4.5f * u), s.width, StrokeCap.Round)
        drawLine(tint, Offset(14.5f * u, 4.5f * u), Offset(14.5f * u, 6.5f * u), s.width, StrokeCap.Round)
        val can = Path().apply {
            moveTo(6.5f * u, 6.5f * u)
            lineTo(7.4f * u, 19f * u)
            quadraticTo(7.6f * u, 20.5f * u, 9.1f * u, 20.5f * u)
            lineTo(14.9f * u, 20.5f * u)
            quadraticTo(16.4f * u, 20.5f * u, 16.6f * u, 19f * u)
            lineTo(17.5f * u, 6.5f * u)
        }
        drawPath(can, tint, style = s)
        drawLine(tint, Offset(10.2f * u, 10f * u), Offset(10.4f * u, 17f * u), s.width, StrokeCap.Round)
        drawLine(tint, Offset(13.8f * u, 10f * u), Offset(13.6f * u, 17f * u), s.width, StrokeCap.Round)
    }
}

@Composable
fun GlobeIcon(iconSize: Dp, tint: Color, modifier: Modifier = Modifier) {
    IconCanvas(iconSize, modifier) { u ->
        val s = iconStroke(u, 1.8f)
        drawCircle(color = tint, radius = 8.5f * u, center = Offset(12f * u, 12f * u), style = s)
        drawOval(
            color = tint,
            topLeft = Offset(7.5f * u, 3.5f * u),
            size = Size(9f * u, 17f * u),
            style = s,
        )
        drawLine(tint, Offset(3.5f * u, 12f * u), Offset(20.5f * u, 12f * u), s.width, StrokeCap.Round)
    }
}

@Composable
fun FolderIcon(iconSize: Dp, tint: Color, modifier: Modifier = Modifier) {
    IconCanvas(iconSize, modifier) { u ->
        val s = iconStroke(u, 1.8f)
        val folder = Path().apply {
            moveTo(3.5f * u, 7.5f * u)
            quadraticTo(3.5f * u, 5.5f * u, 5.5f * u, 5.5f * u)
            lineTo(9.5f * u, 5.5f * u)
            lineTo(11.5f * u, 8f * u)
            lineTo(18.5f * u, 8f * u)
            quadraticTo(20.5f * u, 8f * u, 20.5f * u, 10f * u)
            lineTo(20.5f * u, 17.5f * u)
            quadraticTo(20.5f * u, 19.5f * u, 18.5f * u, 19.5f * u)
            lineTo(5.5f * u, 19.5f * u)
            quadraticTo(3.5f * u, 19.5f * u, 3.5f * u, 17.5f * u)
            close()
        }
        drawPath(folder, tint, style = s)
    }
}

@Composable
fun MailIcon(iconSize: Dp, tint: Color, modifier: Modifier = Modifier) {
    IconCanvas(iconSize, modifier) { u ->
        val s = iconStroke(u, 1.8f)
        drawRoundRect(
            color = tint,
            topLeft = Offset(3.5f * u, 5.5f * u),
            size = Size(17f * u, 13f * u),
            cornerRadius = CornerRadius(2.5f * u, 2.5f * u),
            style = s,
        )
        drawLine(tint, Offset(4.5f * u, 8f * u), Offset(12f * u, 13f * u), s.width, StrokeCap.Round)
        drawLine(tint, Offset(19.5f * u, 8f * u), Offset(12f * u, 13f * u), s.width, StrokeCap.Round)
    }
}

@Composable
fun QrCodeIcon(iconSize: Dp, tint: Color, modifier: Modifier = Modifier) {
    IconCanvas(iconSize, modifier) { u ->
        val s = iconStroke(u, 1.8f)
        listOf(4f to 4f, 14f to 4f, 4f to 14f).forEach { (x, y) ->
            drawRoundRect(
                color = tint,
                topLeft = Offset(x * u, y * u),
                size = Size(6f * u, 6f * u),
                cornerRadius = CornerRadius(1f * u, 1f * u),
                style = s,
            )
            drawRect(
                color = tint,
                topLeft = Offset((x + 2f) * u, (y + 2f) * u),
                size = Size(2f * u, 2f * u),
            )
        }
        listOf(14f to 14f, 18f to 14f, 14f to 18f, 18f to 18f).forEach { (x, y) ->
            drawRoundRect(
                color = tint,
                topLeft = Offset(x * u, y * u),
                size = Size(2f * u, 2f * u),
                cornerRadius = CornerRadius(0.6f * u, 0.6f * u),
            )
        }
    }
}

@Composable
fun ScanIcon(iconSize: Dp, tint: Color, modifier: Modifier = Modifier) {
    IconCanvas(iconSize, modifier) { u ->
        val s = iconStroke(u, 1.8f)
        listOf(
            listOf(4f to 9f, 4f to 5f, 8f to 5f),
            listOf(16f to 5f, 20f to 5f, 20f to 9f),
            listOf(20f to 15f, 20f to 19f, 16f to 19f),
            listOf(8f to 19f, 4f to 19f, 4f to 15f),
        ).forEach { corner ->
            val path = Path().apply {
                moveTo(corner[0].first * u, corner[0].second * u)
                lineTo(corner[1].first * u, corner[1].second * u)
                lineTo(corner[2].first * u, corner[2].second * u)
            }
            drawPath(path, tint, style = s)
        }
        drawLine(tint, Offset(7f * u, 12f * u), Offset(17f * u, 12f * u), s.width, StrokeCap.Round)
    }
}

@Composable
fun MoreIcon(iconSize: Dp, tint: Color, modifier: Modifier = Modifier) {
    IconCanvas(iconSize, modifier) { u ->
        listOf(6f, 12f, 18f).forEach { x ->
            drawCircle(color = tint, radius = 1.8f * u, center = Offset(x * u, 12f * u))
        }
    }
}

@Composable
fun DragHandleIcon(iconSize: Dp, tint: Color, modifier: Modifier = Modifier) {
    IconCanvas(iconSize, modifier) { u ->
        val s = iconStroke(u, 1.8f)
        listOf(8f, 12f, 16f).forEach { y ->
            drawLine(tint, Offset(5f * u, y * u), Offset(19f * u, y * u), s.width, StrokeCap.Round)
        }
    }
}
