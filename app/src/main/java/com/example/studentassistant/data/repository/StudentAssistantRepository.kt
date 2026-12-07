package com.example.studentassistant.data.repository

import com.example.studentassistant.data.dao.SubjectDao
import com.example.studentassistant.data.dao.TaskDao
import com.example.studentassistant.data.entity.SubjectEntity
import com.example.studentassistant.data.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

/**
 * Общая точка доступа к локальным задачам и предметам.
 *
 * UI и ViewModel должны обращаться к этому классу, а не выполнять SQL-запросы.
 */
class StudentAssistantRepository(
    private val taskDao: TaskDao,
    private val subjectDao: SubjectDao
) {
    fun observeTasks(): Flow<List<TaskEntity>> = taskDao.observeAll()

    fun observeActiveTasks(): Flow<List<TaskEntity>> = taskDao.observeActive()

    fun observeCompletedTasks(): Flow<List<TaskEntity>> = taskDao.observeCompleted()

    fun observeSubjects(): Flow<List<SubjectEntity>> = subjectDao.observeAll()

    fun observeTasksBySubject(subjectId: Long): Flow<List<TaskEntity>> =
        taskDao.observeBySubject(subjectId)

    fun observeTasksByDate(epochDay: Long): Flow<List<TaskEntity>> =
        taskDao.observeByDate(epochDay)

    fun observeTasksInDateRange(fromEpochDay: Long, toEpochDay: Long): Flow<List<TaskEntity>> =
        taskDao.observeInDateRange(fromEpochDay, toEpochDay)

    suspend fun addTask(task: TaskEntity): Long {
        require(task.title.isNotBlank()) { "Название задачи не может быть пустым" }
        return taskDao.insert(task.copy(title = task.title.trim()))
    }

    suspend fun updateTask(task: TaskEntity) {
        require(task.title.isNotBlank()) { "Название задачи не может быть пустым" }
        taskDao.update(task.copy(title = task.title.trim()))
    }

    suspend fun setTaskCompleted(taskId: Long, completed: Boolean) {
        taskDao.updateCompletion(taskId, completed)
    }

    suspend fun deleteTask(task: TaskEntity) {
        taskDao.delete(task)
    }

    /**
     * Возвращает -1, если предмет с таким названием уже существует.
     */
    suspend fun addSubject(name: String): Long {
        val normalizedName = name.trim()
        require(normalizedName.isNotEmpty()) { "Название предмета не может быть пустым" }

        if (subjectDao.findByName(normalizedName) != null) {
            return -1L
        }

        return subjectDao.insert(SubjectEntity(name = normalizedName))
    }

    suspend fun updateSubject(subject: SubjectEntity) {
        val normalizedName = subject.name.trim()
        require(normalizedName.isNotEmpty()) { "Название предмета не может быть пустым" }
        subjectDao.update(subject.copy(name = normalizedName))
    }

    suspend fun deleteSubject(subject: SubjectEntity) {
        subjectDao.delete(subject)
    }
}
