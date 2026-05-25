package org.serpent.timer_front.checkin.entity

import kotlinx.serialization.Serializable

@Serializable
data class CheckInRecord(
    var id: Long = 0,
    var taskId: Long = 0,
    var date: String = "" // yyyy-MM-dd
)
