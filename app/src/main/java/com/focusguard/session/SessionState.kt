package com.focusguard.session

enum class State { IDLE, RUNNING, PAUSED, UNLOCKED, FINISHED }

fun allowed(from: State, to: State) = to in when (from) {
    State.IDLE -> setOf(State.RUNNING)
    State.RUNNING -> setOf(State.PAUSED, State.UNLOCKED, State.FINISHED)
    State.PAUSED -> setOf(State.RUNNING, State.FINISHED)
    State.UNLOCKED -> setOf(State.RUNNING, State.FINISHED)
    State.FINISHED -> setOf(State.IDLE)
}

