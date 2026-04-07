package com.example.todolab.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String? = null, //I really love this feature in similar applications, so it is here)
    val isCompleted: Boolean = false //execution flag
)