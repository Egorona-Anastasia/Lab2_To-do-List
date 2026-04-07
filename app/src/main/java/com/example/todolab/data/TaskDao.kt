package com.example.todolab.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao // data access object
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY id DESC")
    fun getAllTasks(): Flow<List<Task>>
    //automatically updates
    //+ operations are called from the root.
    @Insert
    suspend fun insert(task: Task)
    @Update
    suspend fun update(task: Task)
    @Delete
    suspend fun delete(task: Task)
}