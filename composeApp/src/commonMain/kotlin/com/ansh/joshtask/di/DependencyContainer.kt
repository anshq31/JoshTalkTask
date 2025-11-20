package com.ansh.joshtask.di

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.logs.LogSqliteDriver
import com.ansh.joshtask.TaskDataBase
import com.ansh.joshtask.data.ApiClient
import com.ansh.joshtask.data.taskTypeAdapter
import comanshjoshtask.db.TaskEntity

object DependencyContainer {

    lateinit var database : TaskDataBase
        private set

    val apiClient by lazy { ApiClient() }

    fun initialize(driver: SqlDriver){

        val taskEntityAdapter = TaskEntity.Adapter(
            task_typeAdapter = taskTypeAdapter
        )

        database = TaskDataBase(driver,taskEntityAdapter)
    }
}