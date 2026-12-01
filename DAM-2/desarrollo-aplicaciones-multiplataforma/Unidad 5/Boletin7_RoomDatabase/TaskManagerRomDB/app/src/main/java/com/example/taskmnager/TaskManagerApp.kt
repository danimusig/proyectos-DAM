package com.example.taskmnager

import android.app.Application
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.example.taskmnager.database.TasksDatabase
import kotlinx.coroutines.Dispatchers

class TaskManagerApp : Application() {

    companion object {
        lateinit var database: TasksDatabase
    }

    override fun onCreate() {
        super.onCreate()
        database = Room.databaseBuilder<TasksDatabase>(
            context = this,
            name = "tasks-db"
        )
            .setDriver(AndroidSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    }
}
