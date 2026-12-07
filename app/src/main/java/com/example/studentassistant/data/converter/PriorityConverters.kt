package com.example.studentassistant.data.converter

import androidx.room.TypeConverter
import com.example.studentassistant.data.model.TaskPriority

class PriorityConverters {
    @TypeConverter
    fun fromPriority(priority: TaskPriority): String = priority.name

    @TypeConverter
    fun toPriority(value: String): TaskPriority =
        runCatching { TaskPriority.valueOf(value) }
            .getOrDefault(TaskPriority.MEDIUM)
}
