package com.example.studentassistant

import android.app.DatePickerDialog
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.studentassistant.data.StudentAssistantDatabase
import com.example.studentassistant.data.dao.SubjectDao
import com.example.studentassistant.data.entity.SubjectEntity
import com.example.studentassistant.data.entity.TaskEntity
import com.example.studentassistant.data.model.TaskPriority
import com.example.studentassistant.data.repository.StudentAssistantRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

private enum class AppPage {
    LIST,
    DETAILS,
    EDITOR
}

private data class InitialTask(
    val title: String,
    val subject: String,
    val date: LocalDate,
    val completed: Boolean,
    val priority: TaskPriority
)

private val initialTasks = listOf(
    InitialTask("Подготовить доклад", "История", LocalDate.of(2026, 12, 10), false, TaskPriority.HIGH),
    InitialTask("Решить задачи", "Математика", LocalDate.of(2026, 12, 11), true, TaskPriority.MEDIUM),
    InitialTask("Прочитать главу", "Литература", LocalDate.of(2026, 12, 12), false, TaskPriority.LOW),
    InitialTask("Сделать презентацию", "Информатика", LocalDate.of(2026, 12, 13), false, TaskPriority.HIGH),
    InitialTask("Выучить слова", "Английский язык", LocalDate.of(2026, 12, 14), true, TaskPriority.MEDIUM)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                StudentAssistantApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentAssistantApp() {
    val context = LocalContext.current
    val repository = remember(context) {
        val database = StudentAssistantDatabase.getInstance(context)
        StudentAssistantRepository(
            taskDao = database.taskDao(),
            subjectDao = database.subjectDao()
        )
    }

    val tasks by repository.observeTasks().collectAsState(initial = emptyList())
    val subjects by repository.observeSubjects().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    var isInitializing by remember { mutableStateOf(true) }
    var page by remember { mutableStateOf(AppPage.LIST) }
    var selectedTaskId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(repository) {
        if (repository.observeTasks().first().isEmpty()) {
            val knownSubjects = repository.observeSubjects().first()
                .associateBy { it.name.trim().lowercase() }
                .toMutableMap()

            val subjectIds = mutableMapOf<String, Long>()
            initialTasks.map { it.subject }.distinct().forEach { subjectName ->
                val key = subjectName.trim().lowercase()
                val existing = knownSubjects[key]
                val subjectId = if (existing != null) {
                    existing.id
                } else {
                    val insertedId = repository.addSubject(subjectName)
                    if (insertedId > 0L) {
                        knownSubjects[key] = SubjectEntity(
                            id = insertedId,
                            name = subjectName
                        )
                        insertedId
                    } else {
                        repository.observeSubjects().first()
                            .first { it.name.trim().equals(subjectName, ignoreCase = true) }
                            .id
                    }
                }
                subjectIds[subjectName] = subjectId
            }

            initialTasks.forEach { initial ->
                repository.addTask(
                    TaskEntity(
                        title = initial.title,
                        subjectId = subjectIds.getValue(initial.subject),
                        deadlineEpochDay = initial.date.toEpochDay(),
                        isCompleted = initial.completed,
                        priority = initial.priority
                    )
                )
            }
        }
        isInitializing = false
    }

    val selectedTask = tasks.firstOrNull { it.id == selectedTaskId }

    fun goBack() {
        page = if (page == AppPage.EDITOR && selectedTaskId != null) {
            AppPage.DETAILS
        } else {
            AppPage.LIST
        }
    }

    BackHandler(enabled = page != AppPage.LIST) {
        goBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (page) {
                            AppPage.LIST -> "Помощник студента"
                            AppPage.DETAILS -> "Подробности задачи"
                            AppPage.EDITOR -> if (selectedTaskId == null) {
                                "Добавление задачи"
                            } else {
                                "Редактирование задачи"
                            }
                        }
                    )
                },
                navigationIcon = {
                    if (page != AppPage.LIST) {
                        TextButton(onClick = { goBack() }) {
                            Text("Назад")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = if (isInitializing) Alignment.Center else Alignment.TopStart
        ) {
            if (isInitializing) {
                CircularProgressIndicator()
            } else {
                when (page) {
                    AppPage.LIST -> TaskListScreen(
                        tasks = tasks,
                        subjects = subjects,
                        onOpen = { task ->
                            selectedTaskId = task.id
                            page = AppPage.DETAILS
                        },
                        onAdd = {
                            selectedTaskId = null
                            page = AppPage.EDITOR
                        },
                        onCompletedChange = { taskId, completed ->
                            scope.launch {
                                repository.setTaskCompleted(taskId, completed)
                            }
                        }
                    )

                    AppPage.DETAILS -> {
                        if (selectedTask != null) {
                            TaskDetails(
                                task = selectedTask,
                                subject = subjects.firstOrNull { it.id == selectedTask.subjectId },
                                onEdit = { page = AppPage.EDITOR },
                                onCompletedChange = { completed ->
                                    scope.launch {
                                        repository.setTaskCompleted(selectedTask.id, completed)
                                    }
                                }
                            )
                        } else {
                            page = AppPage.LIST
                        }
                    }

                    AppPage.EDITOR -> TaskEditorForm(
                        subjects = subjects,
                        initialTask = selectedTask,
                        onAddSubject = { name ->
                            scope.launch {
                                repository.addSubject(name)
                            }
                        },
                        onSave = { title, subjectId, deadlineEpochDay, priority ->
                            scope.launch {
                                val task = TaskEntity(
                                    id = selectedTask?.id ?: 0L,
                                    title = title,
                                    subjectId = subjectId,
                                    deadlineEpochDay = deadlineEpochDay,
                                    isCompleted = selectedTask?.isCompleted ?: false,
                                    priority = priority
                                )
                                if (task.id == 0L) {
                                    repository.addTask(task)
                                } else {
                                    repository.updateTask(task)
                                }
                                page = AppPage.LIST
                                selectedTaskId = null
                            }
                        },
                        onCancel = { goBack() }
                    )
                }
            }
        }
    }
}

enum class CompletionFilter(val title: String) {
    ALL("Все"),
    ACTIVE("Активные"),
    COMPLETED("Выполненные")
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
fun DateFilterField(
    selectedDate: LocalDate?,
    onDateSelected: (LocalDate) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(
            onClick = {
                val date = selectedDate ?: LocalDate.now()
                DatePickerDialog(
                    context,
                    { _, year, month, day ->
                        onDateSelected(LocalDate.of(year, month + 1, day))
                    },
                    date.year,
                    date.monthValue - 1,
                    date.dayOfMonth
                ).show()
            },
            modifier = Modifier.weight(1f)
        ) {
            Text(
                selectedDate?.let {
                    "${it.dayOfMonth.toString().padStart(2, '0')}." +
                        "${it.monthValue.toString().padStart(2, '0')}.${it.year}"
                } ?: "Фильтр по дате"
            )
        }

        if (selectedDate != null) {
            TextButton(onClick = onClear) {
                Text("Сбросить")
            }
        }
    }
}

@Composable
fun TaskListScreen(
    tasks: List<TaskEntity>,
    subjects: List<SubjectEntity>,
    onOpen: (TaskEntity) -> Unit,
    onAdd: () -> Unit,
    onCompletedChange: (Long, Boolean) -> Unit
) {
    var selectedSubjectId by remember { mutableStateOf<Long?>(null) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }
    var completionFilter by remember { mutableStateOf(CompletionFilter.ALL) }

    val selectedEpochDay = selectedDate?.toEpochDay()
    val filteredTasks = tasks.filter { task ->
        val matchesSubject = selectedSubjectId == null ||
            task.subjectId == selectedSubjectId
        val matchesDate = selectedEpochDay == null ||
            task.deadlineEpochDay == selectedEpochDay
        val matchesCompletion = when (completionFilter) {
            CompletionFilter.ALL -> true
            CompletionFilter.ACTIVE -> !task.isCompleted
            CompletionFilter.COMPLETED -> task.isCompleted
        }

        matchesSubject && matchesDate && matchesCompletion
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Button(
            onClick = onAdd,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Добавить задачу")
        }

        Spacer(Modifier.height(12.dp))

        TaskListFilterBar(
            subjects = subjects,
            selectedSubjectId = selectedSubjectId,
            onSubjectSelected = { selectedSubjectId = it },
            selectedCompletionFilter = completionFilter,
            onCompletionFilterSelected = { completionFilter = it }
        )

        Spacer(Modifier.height(8.dp))

        DateFilterField(
            selectedDate = selectedDate,
            onDateSelected = { selectedDate = it },
            onClear = { selectedDate = null }
        )

        Spacer(Modifier.height(12.dp))

        when {
            tasks.isEmpty() -> {
                Text("Список пуст")
            }

            filteredTasks.isEmpty() -> {
                Text("По выбранным фильтрам задач нет")
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredTasks, key = { it.id }) { task ->
                        val subjectName = subjects.firstOrNull {
                            it.id == task.subjectId
                        }?.name ?: "Без предмета"

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpen(task) }
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    task.title,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text("Предмет: $subjectName")
                                Text(
                                    "Срок: ${LocalDate.ofEpochDay(task.deadlineEpochDay)}"
                                )
                                TaskPriorityBadge(task.priority)
                                TaskCompletionToggle(
                                    completed = task.isCompleted,
                                    onCompletedChange = {
                                        onCompletedChange(task.id, it)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TaskDetails(
    task: TaskEntity,
    subject: SubjectEntity?,
    onEdit: () -> Unit,
    onCompletedChange: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            task.title,
            style = MaterialTheme.typography.headlineSmall
        )
        Text("Предмет: ${subject?.name ?: "Без предмета"}")
        Text("Срок выполнения: ${LocalDate.ofEpochDay(task.deadlineEpochDay)}")
        TaskPriorityBadge(task.priority)
        TaskCompletionToggle(
            completed = task.isCompleted,
            onCompletedChange = onCompletedChange
        )
        Button(
            onClick = onEdit,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Редактировать задачу")
        }
    }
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
        Checkbox(
            checked = completed,
            onCheckedChange = onCompletedChange
        )
        Text(if (completed) "Выполнена" else "Не выполнена")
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
            .fillMaxSize()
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
