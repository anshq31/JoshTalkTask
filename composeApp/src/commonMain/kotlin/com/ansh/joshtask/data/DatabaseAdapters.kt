package com.ansh.joshtask.data

import app.cash.sqldelight.ColumnAdapter
import com.ansh.joshtask.domain.TaskType

val taskTypeAdapter = object : ColumnAdapter<TaskType, String>{
    override fun decode(databaseValue: String): TaskType {
        return enumValueOf(databaseValue)
    }

    override fun encode(value: TaskType): String {
        return value.name
    }
}