package com.example.todolab.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.todolab.data.TaskDatabase
import com.example.todolab.data.TaskRepository
//"factory" passes all necessary dependencies when creating a ViewModel instance
class TaskViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TaskViewModel::class.java)) {
            val database = TaskDatabase.getInstance(context)  //ensures that the database is created only once
            val repository = TaskRepository(database.taskDao())
            @Suppress("UNCHECKED_CAST")
            return TaskViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class") //for errors
    }
}