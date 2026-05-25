package org.serpent.timer_front.todo.entity

import kotlinx.serialization.Serializable

@Serializable
class Todo {
    var id: Long = 0
    var title: String = ""
    var content: String = ""
    var repeatType: String = ""
    var status: String = ""
    var createdAt: String = ""
    var updatedAt: String = ""
    var deadline: Long = 0 // 添加截止时间字段（毫秒）
    var priority: String = ""
}