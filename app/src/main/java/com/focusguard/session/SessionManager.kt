package com.focusguard.session

/** Session actions for the screens. Call on the main thread so reads and writes cannot interleave. */
class SessionManager(private val store: Store) {
    fun current() = store.load()
    fun left() = current().left(store.now())

    fun start(minutes: Int): Boolean {
        dismiss()
        val s = current()
        if (s.state != State.IDLE || minutes <= 0) return false
        store.save(s.start(minutes * 60_000L, store.now()))
        return true
    }
    fun pause() = change(State.RUNNING) { it.pause(store.now()) }
    fun resume() = change(State.PAUSED) { it.resume(store.now()) }
    fun unlock() = change(State.RUNNING) { it.unlock(store.now()) }
    fun finish() = change(State.RUNNING, State.PAUSED, State.UNLOCKED) { it.finish(store.now()) }
    fun dismiss() = change(State.FINISHED) { it.reset() }

    private fun change(vararg from: State, next: (Session) -> Session) {
        val s = current()
        if (s.state in from) store.save(next(s))
    }
}
