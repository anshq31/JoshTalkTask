package com.ansh.joshtask.ui.screens.taskHistory

import comanshjoshtask.db.TaskEntity

data class TaskHistoryUiState(
    val tasks: List<TaskEntity> = emptyList(),
    val totalTasks: Long = 0,
    val totalDuration : Long = 0,
    val isLoading : Boolean = true
)
