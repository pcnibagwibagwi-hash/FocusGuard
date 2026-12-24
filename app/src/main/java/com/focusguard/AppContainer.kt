package com.focusguard

import android.app.Application
import android.content.Context
import com.focusguard.data.FocusRepository
import com.focusguard.session.SessionManager
import com.focusguard.session.Store

class AppContainer(context: Context) {
    private val app = context.applicationContext
    val store by lazy { Store(app) }
    val sessionManager by lazy { SessionManager(store) }
    val repository by lazy { FocusRepository(app, store) }
}

class FocusApp : Application() {
    val container by lazy { AppContainer(this) }
}
