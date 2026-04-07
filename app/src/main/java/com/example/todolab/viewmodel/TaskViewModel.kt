package com.example.todolab.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolab.data.Task
import com.example.todolab.data.TaskRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class TaskViewModel(private val repository: TaskRepository) : ViewModel() {

    //  UI compose will change automatically when tasks are changed
    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadTasks()
    }

    // the coroutines are automatically canceled when the ViewModel is destroyed
    private fun loadTasks() {
        viewModelScope.launch {  // launch – creates a new coroutine that does not block the main stream
            repository.getAllTasks()
                .onStart { _isLoading.value = true }  //here catching possible errors and post in logs
                .catch { e -> e.printStackTrace() }
                .collect { taskList ->
                    _tasks.value = taskList
                    _isLoading.value = false
                }
        }
    }

    fun addTask(title: String, description: String?) {
        viewModelScope.launch {
            val newTask = Task(title = title, description = description, isCompleted = false)
            repository.insert(newTask)
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            repository.update(task)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.delete(task)
        }
    }

    fun toggleCompletion(task: Task) {
        val updatedTask = task.copy(isCompleted = !task.isCompleted)
        updateTask(updatedTask)
    }
}