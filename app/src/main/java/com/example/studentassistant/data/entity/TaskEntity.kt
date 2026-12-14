package com.example.studentassistant.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.studentassistant.data.model.TaskPriority

@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["subjectId"]),
        Index(value = ["deadlineEpochDay"])
    ]
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val subjectId: Long? = null,
    // LocalDate.toEpochDay(): формат не зависит от локали устройства.
    val deadlineEpochDay: Long,
    val isCompleted: Boolean = false,
    val priority: TaskPriority = TaskPriority.MEDIUM,

    /**
     * Фактический день, когда пользователь завершил задачу.
     *
     * Храним LocalDate.toEpochDay(), чтобы дата не зависела
     * от формата отображения и языка устройства.
     *
     * null означает, что задача активна или дата её выполнения
     * неизвестна (например, у задач из старой версии приложения).
     */
    val completedAtEpochDay: Long? = null
)
