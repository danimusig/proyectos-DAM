package com.example.taskmnager.database

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update

@Dao
interface TaskDao {
    @Query("SELECT * FROM task_entity")
    suspend fun getAllTasks(): List<TaskEntity>

    @Insert
    suspend fun addTask(taskEntity: TaskEntity): Long

    @Query("SELECT * FROM task_entity WHERE id = :id")
    suspend fun getTaskById(id: Long): TaskEntity?

    @Update
    suspend fun updateTask(taskEntity: TaskEntity)

    @Delete
    suspend fun deleteTask(taskEntity: TaskEntity): Int
}
