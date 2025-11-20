package com.ansh.joshtask.platform

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.ansh.joshtask.TaskDataBase

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver {
        return NativeSqliteDriver(
            TaskDataBase.Schema,
            "TaskDatabase.db"
        )
    }
}