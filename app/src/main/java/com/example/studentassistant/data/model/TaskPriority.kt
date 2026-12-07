package com.example.studentassistant.data.model

/**
 * Приоритет учебной задачи.
 *
 * Значения хранятся в базе данных по имени enum, поэтому не меняй
 * имена LOW, MEDIUM и HIGH без миграции данных.
 */
enum class TaskPriority(val label: String) {
    LOW("Низкий"),
    MEDIUM("Средний"),
    HIGH("Высокий")
}
