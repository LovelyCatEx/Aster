package com.lovelycatv.aster.ui.component.icon

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp

@Composable
internal fun IconCanvas(
    iconSize: Dp,
    modifier: Modifier = Modifier,
    onDraw: DrawScope.(u: Float) -> Unit,
) {
    Canvas(modifier = modifier.size(iconSize)) {
        onDraw(size.minDimension / 24f)
    }
}

internal fun iconStroke(u: Float, width: Float = 1.8f): Stroke = Stroke(
    width = width * u,
    cap = StrokeCap.Round,
    join = StrokeJoin.Round,
)
