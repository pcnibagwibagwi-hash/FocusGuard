package com.focusguard.session

data class Session(val state: State = State.IDLE, val total: Long = 0, val remaining: Long = 0, val since: Long = 0, val until: Long = 0) {
    fun left(now: Long) = if (state == State.RUNNING || state == State.UNLOCKED) (remaining - (now - since)).coerceIn(0, remaining) else remaining
    fun start(ms: Long, now: Long): Session {
        require(state == State.IDLE && ms > 0)
        return Session(State.RUNNING, ms, ms, now)
    }
    fun unlock(now: Long): Session {
        require(state == State.RUNNING)
        return copy(state = State.UNLOCKED, remaining = left(now), since = now, until = now + 300_000)
    }
    fun relock(now: Long) = if (state == State.UNLOCKED && now >= until) copy(state = State.RUNNING, remaining = left(until), since = until) else this
    /** After a reboot the elapsed-time base is meaningless, so the session waits, paused, for the user. */
    fun recover(sameBoot: Boolean, now: Long): Session = when {
        (state == State.RUNNING || state == State.UNLOCKED) && !sameBoot -> copy(state = State.PAUSED)
        state != State.IDLE && state != State.FINISHED && left(now) == 0L -> finish(now)
        else -> relock(now)
    }
    fun finish(now: Long): Session {
        require(allowed(state, State.FINISHED))
        return copy(state = State.FINISHED, remaining = left(now))
    }
    fun reset(): Session {
        require(state == State.FINISHED)
        return Session()
    }
    fun pause(now: Long): Session {
        require(state == State.RUNNING)
        return copy(state = State.PAUSED, remaining = left(now))
    }
    fun resume(now: Long): Session {
        require(state == State.PAUSED)
        return copy(state = State.RUNNING, since = now)
    }
}
