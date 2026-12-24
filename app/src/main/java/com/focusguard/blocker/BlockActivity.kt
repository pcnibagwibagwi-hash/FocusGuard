package com.focusguard.blocker

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.focusguard.MainActivity
import com.focusguard.session.*
import com.focusguard.ui.*

class BlockActivity : ComponentActivity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        enableEdgeToEdge()
        val pkg = intent.getStringExtra("pkg") ?: return finish()
        val info = runCatching { packageManager.getApplicationInfo(pkg, 0) }.getOrNull() ?: return finish()
        val store = Store(this)
        val name = info.loadLabel(packageManager).toString()
        val icon = appIcon(info, packageManager)
        val message = store.message
        setContent {
            FocusTheme {
                Surface(Modifier.fillMaxSize()) {
                    val s = ticking { store.load() }
                    LaunchedEffect(s.state) { if (s.state != State.RUNNING) finish() }
                    BlockScreen(name, icon, message, clock(s.left(store.now()))) {
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    }
                }
            }
        }
    }
}
