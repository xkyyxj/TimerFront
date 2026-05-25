package org.serpent.timer_front.checkin.impl

import org.serpent.timer_front.checkin.CheckInService
import org.serpent.timer_front.checkin.entity.CheckInRecord
import org.serpent.timer_front.checkin.entity.CheckInTask

class CheckInServiceImpl : CheckInService {

    private val tasks = mutableListOf<CheckInTask>()
    private val records = mutableListOf<CheckInRecord>()
    private var nextTaskId = 1L
    private var nextRecordId = 1L

    override suspend fun addTask(task: CheckInTask): Long {
        task.id = nextTaskId++
        tasks.add(task)
        return task.id
    }

    override suspend fun queryAllTasks(): List<CheckInTask> {
        return tasks.toList()
    }

    override suspend fun deleteTask(taskId: Long) {
        tasks.removeAll { it.id == taskId }
        records.removeAll { it.taskId == taskId }
    }

    override suspend fun checkIn(taskId: Long, date: String) {
        if (records.none { it.taskId == taskId && it.date == date }) {
            records.add(CheckInRecord(id = nextRecordId++, taskId = taskId, date = date))
        }
    }

    override suspend fun queryRecordsByTask(taskId: Long): List<CheckInRecord> {
        return records.filter { it.taskId == taskId }
    }
}
