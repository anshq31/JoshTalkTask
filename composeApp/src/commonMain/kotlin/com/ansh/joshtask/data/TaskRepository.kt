package com.ansh.joshtask.data

import com.ansh.joshtask.TaskDataBase
import com.ansh.joshtask.di.DependencyContainer
import com.ansh.joshtask.domain.TaskType
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
class TaskRepository {
    private val db : TaskDataBase
        get() = DependencyContainer.database

    fun saveTask(
        taskType: TaskType,
        durationSec : Int,
        audioPath : String?,
        imagePathOrUrl: String? = null,
        textContent: String? = null
    ){
        val now = Clock.System.now()
        val timeStamp = now.toLocalDateTime(TimeZone.currentSystemDefault()).toString()

        db.taskQueries.insertTask(
            task_type = taskType,
            timestamp = timeStamp,
            duration_sec = durationSec.toLong(),
            audio_path = audioPath,
            image_path_or_url = imagePathOrUrl,
            text_content = textContent
        )
    }

    fun getAllTasks() = db.taskQueries.getAllTasks().executeAsList()

    fun getStats(): Pair<Long, Long>{
        val count = db.taskQueries.getTaskCount().executeAsOne()
        val duration = db.taskQueries.getTotalDuration().executeAsOne().SUM ?: 0L
        return count to duration
    }
}