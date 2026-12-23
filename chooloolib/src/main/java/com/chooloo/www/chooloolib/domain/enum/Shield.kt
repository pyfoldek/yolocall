package com.chooloo.www.chooloolib.domain.enum

/** What happens to an incoming call before the phone rings. */
enum class ScreeningMode { RING, SILENCE, REJECT }

enum class HistoryRetention(val days: Int?) {
    FOREVER(null),
    QUARTER(90),
    MONTH(30),
    WEEK(7),
    DAY(1),
}
