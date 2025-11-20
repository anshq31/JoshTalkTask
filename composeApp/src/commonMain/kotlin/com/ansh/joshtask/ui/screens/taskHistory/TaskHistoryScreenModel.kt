package com.ansh.joshtask.ui.screens.taskHistory

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import com.ansh.joshtask.data.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TaskHistoryScreenModel : ScreenModel {
    private val repository = TaskRepository()
    private val _uiState = MutableStateFlow(TaskHistoryUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData(){
        screenModelScope.launch {
            try {
                val tasks = repository.getAllTasks()
                val (count,duration) = repository.getStats()
                _uiState.update {
                    it.copy(
                        tasks = tasks,
                        totalTasks = count,
                        totalDuration = duration,
                        isLoading = false
                    )
                }
            }catch (e: Exception){
                e.printStackTrace()
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}