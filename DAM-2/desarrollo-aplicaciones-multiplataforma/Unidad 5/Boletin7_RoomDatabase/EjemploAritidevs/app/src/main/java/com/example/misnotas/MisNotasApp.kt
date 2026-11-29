package com.example.misnotas

import android.app.Application
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.example.misnotas.database.TasksDatabase
import kotlinx.coroutines.Dispatchers

class MisNotasApp : Application() {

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