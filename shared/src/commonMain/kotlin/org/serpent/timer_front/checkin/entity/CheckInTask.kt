package org.serpent.timer_front.checkin.entity

import kotlinx.serialization.Serializable

@Serializable
data class CheckInTask(
    var id: Long = 0,
    var title: String = "",
    var cycleType: String = "DAILY", // DAILY, WEEKDAY, HOLIDAY, CUSTOM
    var customDays: List<Int> = emptyList(), // 1-31, for CUSTOM cycle
    var createdAt: String = ""
)
