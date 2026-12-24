package com.focusguard.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.focusguard.ui.FocusColors

@Composable fun FocusTimerRing(fraction: Float, content: @Composable ColumnScope.() -> Unit) =
    Box(Modifier.size(240.dp), Alignment.Center) {
        Canvas(Modifier.fillMaxSize().padding(5.dp)) {
            val width = 10.dp.toPx()
            drawCircle(FocusColors.TimerTrack, style = Stroke(width))
            rotate(-90f) {
                drawArc(Brush.sweepGradient(listOf(FocusColors.Cyan, FocusColors.Blue, FocusColors.Cyan)),
                    0f, 360f * fraction, false, style = Stroke(width, cap = StrokeCap.Round))
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, content = content)
    }
