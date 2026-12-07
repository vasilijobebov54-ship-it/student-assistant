package com.example.studentassistant.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.studentassistant.data.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY deadlineEpochDay ASC, id ASC")
    fun observeAll(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE isCompleted = 0 ORDER BY deadlineEpochDay ASC, id ASC")
    fun observeActive(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE isCompleted = 1 ORDER BY deadlineEpochDay ASC, id ASC")
    fun observeCompleted(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE subjectId = :subjectId ORDER BY deadlineEpochDay ASC, id ASC")
    fun observeBySubject(subjectId: Long): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE deadlineEpochDay = :epochDay ORDER BY id ASC")
    fun observeByDate(epochDay: Long): Flow<List<TaskEntity>>

    @Query(
        "SELECT * FROM tasks WHERE deadlineEpochDay BETWEEN :fromEpochDay AND :toEpochDay " +
            "ORDER BY deadlineEpochDay ASC, id ASC"
    )
    fun observeInDateRange(
        fromEpochDay: Long,
        toEpochDay: Long
    ): Flow<List<TaskEntity>>

    @Insert
    suspend fun insert(task: TaskEntity): Long

    @Update
    suspend fun update(task: TaskEntity)

    @Delete
    suspend fun delete(task: TaskEntity)

    @Query("UPDATE tasks SET isCompleted = :completed WHERE id = :taskId")
    suspend fun updateCompletion(taskId: Long, completed: Boolean): Int
}
