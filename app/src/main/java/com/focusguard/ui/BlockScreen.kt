package com.focusguard.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.focusguard.ui.components.*

@Composable fun BlockScreen(name: String, icon: ImageBitmap, message: String, remaining: String, onBack: () -> Unit) =
    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxWidth().height(180.dp).align(Alignment.BottomCenter)) {
            val wave = Path().apply {
                moveTo(0f, size.height * 0.2f)
                cubicTo(size.width * 0.3f, size.height * 0.7f, size.width * 0.7f, 0f, size.width, size.height * 0.4f)
                lineTo(size.width, size.height); lineTo(0f, size.height); close()
            }
            drawPath(wave, FocusColors.Blue.copy(alpha = 0.15f))
        }
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(20.dp),
            Arrangement.spacedBy(24.dp, Alignment.CenterVertically), Alignment.CenterHorizontally) {
            Image(icon, null, Modifier.size(80.dp))
            Text("$name can wait.\n$message", style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            FocusCard {
                Text(remaining, style = MaterialTheme.typography.displayLarge)
                Text("left in this session", color = FocusColors.TextSecondary)
            }
            FocusPrimaryButton("←  Back to Focus", onBack)
        }
    }
