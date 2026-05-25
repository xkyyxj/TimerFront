package org.serpent.timer_front.todo

import org.serpent.timer_front.todo.entity.Todo

interface TodoService {

    suspend fun addTodoItem(todoItem: Todo) : Long

    suspend fun queryAllTodoItem() : List<Todo>

}