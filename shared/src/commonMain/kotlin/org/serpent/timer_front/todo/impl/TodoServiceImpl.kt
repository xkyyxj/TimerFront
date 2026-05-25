package org.serpent.timer_front.todo.impl

import org.serpent.timer_front.common.constant.ConstantValue
import org.serpent.timer_front.common.entity.CommonResponseDTO
import org.serpent.timer_front.net.NetService
import org.serpent.timer_front.todo.TodoService
import org.serpent.timer_front.todo.entity.Todo

class TodoServiceImpl: TodoService {

    override suspend fun addTodoItem(todoItem: Todo) : Long {
        val response = NetService.post<CommonResponseDTO<Long>, Todo>(ConstantValue.ADD_TODO, todoItem)
        // TODO -- 处理一下返回的ID信息
        return response.data ?: 0
    }

    override suspend fun queryAllTodoItem() : List<Todo> {
        val response = NetService.get<CommonResponseDTO<List<Todo>>>(ConstantValue.QUERY_TODO)
        return response.data ?: emptyList()
    }
}