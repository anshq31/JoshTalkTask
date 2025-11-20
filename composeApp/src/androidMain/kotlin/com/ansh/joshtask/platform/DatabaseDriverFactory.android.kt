package com.ansh.joshtask.platform

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.ansh.joshtask.TaskDataBase

actual class DatabaseDriverFactory(private val context : Context){
    actual fun createDriver(): SqlDriver {
        return AndroidSqliteDriver(TaskDataBase.Schema, context,"TaskDatabase.db")
    }
}