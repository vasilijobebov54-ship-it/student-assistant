package com.example.studentassistant.data.repository

import com.example.studentassistant.data.dao.SubjectDao
import com.example.studentassistant.data.dao.TaskDao
import com.example.studentassistant.data.entity.SubjectEntity
import com.example.studentassistant.data.entity.TaskEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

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

        // Сверяемся с записью в базе, а не только с данными формы.
        // Так мы не потеряем дату выполнения, когда пользователь
        // редактирует название или срок уже выполненной задачи.
        val existingTask = taskDao.findById(task.id)

        val completionDate = when {
            // Активная задача не должна иметь дату выполнения.
            !task.isCompleted -> null

            // Если запись уже была выполнена, сохраняем её дату.
            // В том числе сохраняем null у старых задач: неизвестную
            // историческую дату нельзя заменять сегодняшней.
            existingTask?.isCompleted == true -> existingTask.completedAtEpochDay

            // Если задача стала выполненной при обновлении,
            // фиксируем текущий день.
            else -> LocalDate.now().toEpochDay()
        }

        taskDao.update(
            task.copy(
                title = task.title.trim(),
                completedAtEpochDay = completionDate
            )
        )
    }

    suspend fun setTaskCompleted(taskId: Long, completed: Boolean) {
        // Фиксируем локальную календарную дату именно в момент
        // изменения статуса. При снятии отметки передаём null,
        // чтобы задача больше не попадала в статистику выполненных.
        val completionDate = if (completed) {
            LocalDate.now().toEpochDay()
        } else {
            null
        }

        taskDao.updateCompletion(taskId, completed, completionDate)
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
