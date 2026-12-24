package com.focusguard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.focusguard.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        enableEdgeToEdge()
        com.focusguard.routine.scheduleAll(applicationContext)
        val store = (application as FocusApp).container.store
        setContent { FocusTheme { FocusNav(store) } }
    }
}
