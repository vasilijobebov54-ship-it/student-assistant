package com.example.studentassistant

import android.app.DatePickerDialog
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import com.example.studentassistant.data.model.TaskPriority
import com.example.studentassistant.data.entity.TaskEntity
import com.example.studentassistant.data.entity.SubjectEntity
import androidx.compose.ui.Alignment
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.time.LocalDate

data class StudyTask(
    val id: Int,
    val title: String,
    val subject: String,
    val deadline: String,
    val completed: Boolean
)

val sampleTasks = listOf(
    StudyTask(1, "Подготовить доклад", "История", "10.12.2026", false),
    StudyTask(2, "Решить задачи", "Математика", "11.12.2026", true),
    StudyTask(3, "Прочитать главу", "Литература", "12.12.2026", false),
    StudyTask(4, "Сделать презентацию", "Информатика", "13.12.2026", false),
    StudyTask(5, "Выучить слова", "Английский язык", "14.12.2026", true)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme { StudentAssistantApp() }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentAssistantApp(tasks: List<StudyTask> = sampleTasks) {
    var page by remember { mutableStateOf("list") }
    var selectedTask by remember { mutableStateOf<StudyTask?>(null) }

    fun goBack() { page = "list" }
    BackHandler(enabled = page != "list") { goBack() }

    Scaffold(
        topBar = {
            TopAppBar(
                    title = { Text(when(page) {
                        "details" -> "Подробности задачи"
                        "add" -> "Добавление задачи"
                        else -> "Помощник студента"
                    }) },
                    navigationIcon = {
                        if (page != "list") {
                            TextButton(onClick = { goBack() }) { Text("Назад") }
                        }
                    }
                )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when(page) {
                "details" -> selectedTask?.let { TaskDetails(it) }
                "add" -> AddTaskForm(onBack = { goBack() })
                else -> TaskListScreen(tasks, onOpen = {
                    selectedTask = it
                    page = "details"
                }, onAdd = { page = "add" })
            }
        }
    }
}

@Composable
fun TaskListScreen(
    tasks: List<StudyTask>,
    onOpen: (StudyTask) -> Unit,
    onAdd: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Button(onClick = onAdd) { Text("Добавить задачу") }
        Spacer(Modifier.height(12.dp))
        if (tasks.isEmpty()) {
            Text("Список пуст")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tasks, key = { it.id }) { task ->
                    Card(Modifier.fillMaxWidth().clickable { onOpen(task) }) {
                        Column(Modifier.padding(16.dp)) {
                            Text(task.title, style = MaterialTheme.typography.titleMedium)
                            Text("Предмет: ${task.subject}")
                            Text("Срок: ${task.deadline}")
                            Text(if (task.completed) "Выполнена" else "Не выполнена")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TaskDetails(task: StudyTask) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(task.title, style = MaterialTheme.typography.headlineSmall)
        Text("Предмет: ${task.subject}")
        Text("Срок выполнения: ${task.deadline}")
        Text("Статус: ${if (task.completed) "Выполнена" else "Не выполнена"}")
    }
}

@Composable
fun AddTaskForm(onBack: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var deadline by remember { mutableStateOf(LocalDate.now()) }
    val context = LocalContext.current

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Название") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Предмет") }, modifier = Modifier.fillMaxWidth())
        Text("Срок: ${deadline.dayOfMonth.toString().padStart(2, '0')}.${deadline.monthValue.toString().padStart(2, '0')}.${deadline.year}")
        Button(onClick = {
            DatePickerDialog(context, { _, year, month, day ->
                deadline = LocalDate.of(year, month + 1, day)
            }, deadline.year, deadline.monthValue - 1, deadline.dayOfMonth).show()
        }) { Text("Выбрать дату") }
        Button(onClick = { /* Этап 1: сохранение не реализовано */ }) { Text("Сохранить") }
        TextButton(onClick = onBack) { Text("Назад к списку") }
    }
}

// -----------------------------------------------------------------------------
// Компоненты второго модуля: предметы, приоритеты, статусы и редактирование.
// Размещены в существующем MainActivity.kt, чтобы не создавать новые каталоги.
// -----------------------------------------------------------------------------

enum class CompletionFilter(val title: String) {
    ALL("Все"),
    ACTIVE("Активные"),
    COMPLETED("Выполненные")
}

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

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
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
                ) { Text("Добавить") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Отмена") }
            }
        )
    }
}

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
        ) { Text(selectedName) }

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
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
        Checkbox(checked = completed, onCheckedChange = onCompletedChange)
        Text(if (completed) "Выполнена" else "Не выполнена")
    }
}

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
            initialTask?.deadlineEpochDay?.let { LocalDate.ofEpochDay(it) } ?: LocalDate.now()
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
        ) { Text("Выбрать дату") }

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
        ) { Text("Отмена") }
    }
}

