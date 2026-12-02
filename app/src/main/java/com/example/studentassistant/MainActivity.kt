package com.example.studentassistant

import android.app.DatePickerDialog
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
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

@Composable
fun StudentAssistantApp(tasks: List<StudyTask> = sampleTasks) {
    var page by remember { mutableStateOf("list") }
    var selectedTask by remember { mutableStateOf<StudyTask?>(null) }

    fun goBack() { page = "list" }
    BackHandler(enabled = page != "list") { goBack() }

    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            @Composable
            fun Toolbar() {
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
            Toolbar()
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
            Spacer(Modifier.height(8.dp))
            Button(onClick = onAdd) { Text("Добавить задачу") }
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
