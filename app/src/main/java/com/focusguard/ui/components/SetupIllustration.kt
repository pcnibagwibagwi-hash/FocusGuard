package com.focusguard.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.focusguard.ui.FocusColors

/** Phone with an accessibility figure and switch, over a soft wave. */
@Composable fun SetupIllustration() = Canvas(Modifier.fillMaxWidth().height(160.dp)) {
    val u = 1.dp.toPx()
    val x = size.width / 2
    val wave = Path().apply {
        moveTo(0f, 80 * u); cubicTo(x * 0.6f, 160 * u, x * 1.4f, 20 * u, size.width, 90 * u)
        lineTo(size.width, size.height); lineTo(0f, size.height); close()
    }
    drawPath(wave, FocusColors.Blue.copy(alpha = 0.14f))
    drawRoundRect(FocusColors.Secondary, Offset(x - 50 * u, 4 * u), Size(100 * u, 156 * u), CornerRadius(14 * u))
    drawRoundRect(FocusColors.TextDisabled, Offset(x - 50 * u, 4 * u), Size(100 * u, 156 * u),
        CornerRadius(14 * u), Stroke(4 * u))
    drawCircle(FocusColors.Cyan, 7 * u, Offset(x, 34 * u))
    listOf(-22f to 46f to (22f to 46f), 0f to 46f to (0f to 68f), 0f to 66f to (-13f to 90f),
        0f to 66f to (13f to 90f)).forEach { (a, b) ->
        drawLine(FocusColors.Cyan, Offset(x + a.first * u, a.second * u), Offset(x + b.first * u, b.second * u),
            6 * u, StrokeCap.Round)
    }
    drawRoundRect(FocusColors.PrimaryGradient, Offset(x - 28 * u, 110 * u), Size(56 * u, 28 * u), CornerRadius(14 * u))
    drawCircle(Color.White, 11 * u, Offset(x + 14 * u, 124 * u))
}
