package com.focusguard.ui

import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.focusguard.blocker.*
import com.focusguard.session.*
import kotlinx.coroutines.delay

@Composable fun <T> ticking(every: Long = 250, read: () -> T): T {
    var v by remember { mutableStateOf(read()) }
    LaunchedEffect(Unit) { while (true) { v = read(); delay(every) } }
    return v
}
fun clock(ms: Long) = ((ms + 999) / 1000).let { "%02d:%02d".format(it / 60, it % 60) }
fun appIcon(i: ApplicationInfo, pm: PackageManager) = i.loadIcon(pm).toBitmap(128, 128).asImageBitmap()

