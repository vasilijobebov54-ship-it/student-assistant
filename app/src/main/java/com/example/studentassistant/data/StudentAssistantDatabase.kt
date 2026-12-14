package com.example.studentassistant.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.TypeConverters
import com.example.studentassistant.data.converter.PriorityConverters
import com.example.studentassistant.data.dao.SubjectDao
import com.example.studentassistant.data.dao.TaskDao
import com.example.studentassistant.data.entity.SubjectEntity
import com.example.studentassistant.data.entity.TaskEntity

@Database(
    entities = [SubjectEntity::class, TaskEntity::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(PriorityConverters::class)
abstract class StudentAssistantDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun subjectDao(): SubjectDao

    companion object {
        /**
         * Миграция с версии 1 на версию 2.
         *
         * Добавляем nullable-столбец с датой фактического выполнения.
         * SQLite заполнит его значением NULL для существующих записей.
         * Это сохраняет старые задачи и не придумывает им дату выполнения.
         */
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE tasks ADD COLUMN completedAtEpochDay INTEGER"
                )
            }
        }

        @Volatile
        private var instance: StudentAssistantDatabase? = null

        fun getInstance(context: Context): StudentAssistantDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudentAssistantDatabase::class.java,
                    "student_assistant.db"
                )
                    // Без зарегистрированной миграции Room откажется открыть
                    // существующую базу версии 1 после обновления приложения.
                    .addMigrations(MIGRATION_1_2)
                    .build().also { instance = it }
            }
    }
}
