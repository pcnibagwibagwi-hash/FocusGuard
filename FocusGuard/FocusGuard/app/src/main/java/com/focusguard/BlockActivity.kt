package com.focusguard

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay

class BlockActivity : ComponentActivity() {
    private var message by mutableStateOf("")
    private var app by mutableStateOf("")

    private fun show(i: Intent) {
        message = Store.message(this)
        app = i.getStringExtra("app")?.let {
            runCatching { packageManager.getApplicationLabel(packageManager.getApplicationInfo(it, 0)).toString() }.getOrNull()
        } ?: ""
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.getBooleanExtra("fresh", true)) show(intent)
    }

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        show(intent)
        setContent {
            Theme {
                var left by remember { mutableLongStateOf(Store.left(this@BlockActivity)) }
                LaunchedEffect(Unit) {
                    while (Store.active(this@BlockActivity)) { left = Store.left(this@BlockActivity); delay(500) }
                    finish()
                }
                BackHandler { startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); finish() }
                Column(Modifier.fillMaxSize().safeDrawingPadding().padding(32.dp), Arrangement.Center, Alignment.CenterHorizontally) {
                    Text("FOCUS GUARD", color = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.height(16.dp))
                    if (app.isNotEmpty()) Text("$app is blocked")
                    Spacer(Modifier.height(16.dp))
                    Text(message, fontSize = 28.sp, lineHeight = 36.sp, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(24.dp))
                    Text("%02d:%02d of focus left".format(left / 60_000, left / 1000 % 60))
                    Spacer(Modifier.height(32.dp))
                    Button({
                        startActivity(Intent(this@BlockActivity, MainActivity::class.java).putExtra("tab", 2)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
                        finish()
                    }) { Text("Return to Focus") }
                }
            }
        }
    }
}
