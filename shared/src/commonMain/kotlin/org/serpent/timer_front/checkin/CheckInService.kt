package org.serpent.timer_front.checkin

import org.serpent.timer_front.checkin.entity.CheckInRecord
import org.serpent.timer_front.checkin.entity.CheckInTask

interface CheckInService {

    suspend fun addTask(task: CheckInTask): Long

    suspend fun queryAllTasks(): List<CheckInTask>

    suspend fun deleteTask(taskId: Long)

    suspend fun checkIn(taskId: Long, date: String)

    suspend fun queryRecordsByTask(taskId: Long): List<CheckInRecord>
}
