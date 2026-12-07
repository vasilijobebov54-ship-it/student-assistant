# Компоненты интерфейса для части Артёма

Дата: 07.12.2026.

Файл компонентов:
`app/src/main/java/com/example/studentassistant/ui/components/ArtemTaskComponents.kt`

## Что содержит файл

- `SubjectPickerField` — выбор предмета в форме и диалог добавления нового предмета.
- `SubjectFilterField` — фильтр по предмету; null означает «Все предметы».
- `TaskPrioritySelector` — выбор LOW / MEDIUM / HIGH.
- `TaskPriorityBadge` — отображение приоритета в карточке.
- `TaskCompletionToggle` — переключение статуса выполнения.
- `TaskListFilterBar` — объединяет фильтр предмета и статуса.
- `TaskEditorForm` — общая форма создания и редактирования задачи.
- `CompletionFilter` — состояния списка: все / активные / выполненные.

## Как Артёму подключить файл

1. В Android Studio открой пакет `app/src/main/java/com/example/studentassistant`.
2. Создай пакеты `ui` и внутри него `components`, если их ещё нет.
3. Создай файл `ArtemTaskComponents.kt`.
4. Вставь в него содержимое файла из GitHub без изменения package и импортов.
5. Нажми Sync Project with Gradle Files и запусти сборку.

## Контракт интеграции

Компоненты используют уже существующие:
- `SubjectEntity`
- `TaskEntity`
- `TaskPriority`

Форма не обращается к Room напрямую. Она передаёт действия наружу через callback-функции. Владелец ViewModel/экрана должен:
- передать список предметов из `StudentAssistantRepository.observeSubjects()`;
- обработать `onAddSubject` через coroutine scope и `repository.addSubject(name)`;
- обработать `onSave`: создать или обновить `TaskEntity`, затем вызвать `repository.addTask()` или `repository.updateTask()`;
- передать выбранные значения фильтров в запрос/фильтрацию списка;
- обработать `onCompletedChange` через `repository.setTaskCompleted(taskId, completed)`.

## Пример вызова формы

```kotlin
TaskEditorForm(
    subjects = subjects,
    initialTask = taskForEditing, // null для новой задачи
    onAddSubject = { name -> viewModel.addSubject(name) },
    onSave = { title, subjectId, deadlineEpochDay, priority ->
        viewModel.saveTask(title, subjectId, deadlineEpochDay, priority)
    },
    onCancel = { onBack() }
)
```

Методы `addSubject` и `saveTask` в примере — методы ViewModel, их имена нужно согласовать с фактической реализацией.

## Пример фильтра

```kotlin
TaskListFilterBar(
    subjects = subjects,
    selectedSubjectId = selectedSubjectId,
    onSubjectSelected = { selectedSubjectId = it },
    selectedCompletionFilter = completionFilter,
    onCompletionFilterSelected = { completionFilter = it }
)
```

Компоненты не включают фильтрацию по дате: она остаётся в зоне ответственности Матвея.

## Важное ограничение

Это набор переиспользуемых Compose-компонентов, а не полностью подключённый экран. Для фактического сохранения, загрузки и фильтрации требуется подключить callbacks к ViewModel и Repository. Не отмечать функции как полностью готовые до такой интеграции и проверки на устройстве.
