package com.example.studentassistant.ui.components

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.studentassistant.data.entity.SubjectEntity
import com.example.studentassistant.data.entity.TaskEntity
import com.example.studentassistant.data.model.TaskPriority
import java.time.LocalDate

/**
 * Фильтр списка задач по статусу выполнения.
 */
enum class CompletionFilter(val title: String) {
    ALL("Все"),
    ACTIVE("Активные"),
    COMPLETED("Выполненные")
}

/**
 * Выбор предмета в форме задачи.
 *
 * Добавление предмета передаётся наружу через onAddSubject:
 * ViewModel должна вызвать repository.addSubject(name) в своей coroutine scope.
 */
@Composable
fun SubjectPickerField(
    subjects: List<SubjectEntity>,
    selectedSubjectId: Long?,
    onSubjectSelected: (Long?) -> Unit,
    onAddSubject: (String) -> Unit,
    modifier: Modifier = Modifier,
    allowEmpty: Boolean = true
) {
    var expanded by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var newSubjectName by remember { mutableStateOf("") }
    var subjectError by remember { mutableStateOf<String?>(null) }

    val selectedName = subjects.firstOrNull { it.id == selectedSubjectId }?.name
        ?: if (selectedSubjectId == null) "Без предмета" else "Предмет не найден"

    Column(modifier = modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Предмет: $selectedName")
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            if (allowEmpty) {
                DropdownMenuItem(
                    text = { Text("Без предмета") },
                    onClick = {
                        onSubjectSelected(null)
                        expanded = false
                    }
                )
            }

            subjects.forEach { subject ->
                DropdownMenuItem(
                    text = { Text(subject.name) },
                    onClick = {
                        onSubjectSelected(subject.id)
                        expanded = false
                    }
                )
            }

            DropdownMenuItem(
                text = { Text("Добавить предмет…") },
                onClick = {
                    expanded = false
                    newSubjectName = ""
                    subjectError = null
                    showAddDialog = true
                }
            )
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Новый предмет") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newSubjectName,
                        onValueChange = {
                            newSubjectName = it
                            subjectError = null
                        },
                        label = { Text("Название предмета") },
                        singleLine = true,
                        isError = subjectError != null,
                        modifier = Modifier.fillMaxWidth()
                    )
                    subjectError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val normalized = newSubjectName.trim()
                        when {
                            normalized.isEmpty() -> {
                                subjectError = "Введите название предмета"
                            }
                            subjects.any {
                                it.name.trim().equals(normalized, ignoreCase = true)
                            } -> {
                                subjectError = "Такой предмет уже существует"
                            }
                            else -> {
                                onAddSubject(normalized)
                                showAddDialog = false
                            }
                        }
                    }
                ) {
                    Text("Добавить")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }
}

/**
 * Фильтр по предмету. null означает «Все предметы».
 */
@Composable
fun SubjectFilterField(
    subjects: List<SubjectEntity>,
    selectedSubjectId: Long?,
    onSubjectSelected: (Long?) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedName = subjects.firstOrNull { it.id == selectedSubjectId }?.name
        ?: "Все предметы"

    Column(modifier = modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(selectedName)
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("Все предметы") },
                onClick = {
                    onSubjectSelected(null)
                    expanded = false
                }
            )
            subjects.forEach { subject ->
                DropdownMenuItem(
                    text = { Text(subject.name) },
                    onClick = {
                        onSubjectSelected(subject.id)
                        expanded = false
                    }
                )
            }
        }
    }
}

/**
 * Выбор одного из трёх уровней приоритета.
 */
@Composable
fun TaskPrioritySelector(
    selectedPriority: TaskPriority,
    onPrioritySelected: (TaskPriority) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Приоритет", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TaskPriority.values().forEach { priority ->
                FilterChip(
                    selected = selectedPriority == priority,
                    onClick = { onPrioritySelected(priority) },
                    label = { Text(priority.label) }
                )
            }
        }
    }
}

/**
 * Компактная метка приоритета для карточки задачи.
 */
@Composable
fun TaskPriorityBadge(
    priority: TaskPriority,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Text(
            text = "Приоритет: ${priority.label.lowercase()}",
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}

/**
 * Переключатель статуса выполнения задачи.
 */
@Composable
fun TaskCompletionToggle(
    completed: Boolean,
    onCompletedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = completed,
            onCheckedChange = onCompletedChange
        )
        Text(if (completed) "Выполнена" else "Не выполнена")
    }
}

/**
 * Набор фильтров по статусу и предмету.
 *
 * Фильтрацию дат добавляет отдельный компонент Матвея.
 */
@Composable
fun TaskListFilterBar(
    subjects: List<SubjectEntity>,
    selectedSubjectId: Long?,
    onSubjectSelected: (Long?) -> Unit,
    selectedCompletionFilter: CompletionFilter,
    onCompletionFilterSelected: (CompletionFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SubjectFilterField(
            subjects = subjects,
            selectedSubjectId = selectedSubjectId,
            onSubjectSelected = onSubjectSelected
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CompletionFilter.values().forEach { filter ->
                FilterChip(
                    selected = selectedCompletionFilter == filter,
                    onClick = { onCompletionFilterSelected(filter) },
                    label = { Text(filter.title) }
                )
            }
        }
    }
}

/**
 * Общая форма создания и редактирования задачи.
 *
 * onSave получает:
 * title, subjectId, deadlineEpochDay, priority.
 * ViewModel должна преобразовать эти значения в TaskEntity
 * и вызвать repository.addTask() или repository.updateTask().
 */
@Composable
fun TaskEditorForm(
    subjects: List<SubjectEntity>,
    initialTask: TaskEntity? = null,
    onAddSubject: (String) -> Unit,
    onSave: (String, Long?, Long, TaskPriority) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var title by remember(initialTask?.id) {
        mutableStateOf(initialTask?.title.orEmpty())
    }
    var selectedSubjectId by remember(initialTask?.id) {
        mutableStateOf(initialTask?.subjectId)
    }
    var selectedDate by remember(initialTask?.id) {
        mutableStateOf(
            initialTask?.deadlineEpochDay?.let(LocalDate::ofEpochDay) ?: LocalDate.now()
        )
    }
    var selectedPriority by remember(initialTask?.id) {
        mutableStateOf(initialTask?.priority ?: TaskPriority.MEDIUM)
    }

    val context = LocalContext.current
    val isEditing = initialTask != null

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Название задачи") },
            singleLine = true,
            isError = title.isBlank(),
            modifier = Modifier.fillMaxWidth()
        )

        SubjectPickerField(
            subjects = subjects,
            selectedSubjectId = selectedSubjectId,
            onSubjectSelected = { selectedSubjectId = it },
            onAddSubject = onAddSubject
        )

        TaskPrioritySelector(
            selectedPriority = selectedPriority,
            onPrioritySelected = { selectedPriority = it }
        )

        Text(
            "Срок выполнения: ${selectedDate.dayOfMonth.toString().padStart(2, '0')}." +
                "${selectedDate.monthValue.toString().padStart(2, '0')}.${selectedDate.year}"
        )

        OutlinedButton(
            onClick = {
                DatePickerDialog(
                    context,
                    { _, year, month, day ->
                        selectedDate = LocalDate.of(year, month + 1, day)
                    },
                    selectedDate.year,
                    selectedDate.monthValue - 1,
                    selectedDate.dayOfMonth
                ).show()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Выбрать дату")
        }

        Button(
            onClick = {
                onSave(
                    title.trim(),
                    selectedSubjectId,
                    selectedDate.toEpochDay(),
                    selectedPriority
                )
            },
            enabled = title.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isEditing) "Сохранить изменения" else "Добавить задачу")
        }

        TextButton(
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Отмена")
        }
    }
}
