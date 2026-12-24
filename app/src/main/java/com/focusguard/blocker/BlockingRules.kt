package com.focusguard.blocker

fun isNewAttempt(last: Long?, now: Long) = last == null || now - last !in 0L until 5_000L
