package com.chooloo.www.chooloolib.domain.model

/** A call whose log entry has to go as soon as the system writes it. */
data class PendingTrace(val numberKey: String, val sinceMillis: Long)
