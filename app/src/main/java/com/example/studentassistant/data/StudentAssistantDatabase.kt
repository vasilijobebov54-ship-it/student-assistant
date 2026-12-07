package com.example.studentassistant.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.studentassistant.data.converter.PriorityConverters
import com.example.studentassistant.data.dao.SubjectDao
import com.example.studentassistant.data.dao.TaskDao
import com.example.studentassistant.data.entity.SubjectEntity
import com.example.studentassistant.data.entity.TaskEntity

@Database(
    entities = [SubjectEntity::class, TaskEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(PriorityConverters::class)
abstract class StudentAssistantDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun subjectDao(): SubjectDao

    companion object {
        @Volatile
        private var instance: StudentAssistantDatabase? = null

        fun getInstance(context: Context): StudentAssistantDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudentAssistantDatabase::class.java,
                    "student_assistant.db"
                ).build().also { instance = it }
            }
    }
}
