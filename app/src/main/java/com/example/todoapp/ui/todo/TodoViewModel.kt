package com.example.todoapp.ui.todo

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TodoViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TodoRepository(application)

    val todos: StateFlow<List<Todo>> = repository.todos
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addTodo(title: String, description: String) = viewModelScope.launch {
        repository.add(title, description)
    }

    fun updateTodo(id: Long, title: String, description: String) =
        viewModelScope.launch {
            repository.update(id, title, description)
        }

    fun toggle(todo: Todo) = viewModelScope.launch {
        repository.toggle(todo)
    }

    fun delete(todo: Todo) = viewModelScope.launch {
        repository.delete(todo)
    }

    /** Puts a deleted todo back, keeping its original id so the row is unchanged. */
    fun restore(todo: Todo) = viewModelScope.launch {
        repository.restore(todo)
    }
}