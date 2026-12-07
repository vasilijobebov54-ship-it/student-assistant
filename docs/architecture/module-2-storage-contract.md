# Модуль 2: контракт локального хранения

Дата подготовки: 07.12.2026.

## Состав команды

- Владелец репозитория: архитектура, локальное хранение, фильтрация по датам, ассистент и интеграция.
- Сидоров Артём: интерфейс предметов, приоритеты, фильтрация по предметам, статусы и редактирование задач.

Петрухин Егор в новом модуле не участвует. Существующая Git-история не переписывается.

## Текущая схема Room

### SubjectEntity

- id: Long — первичный ключ.
- name: String — название предмета, уникальное без учёта регистра.

### TaskEntity

- id: Long — первичный ключ.
- title: String — название задачи.
- subjectId: Long? — ссылка на предмет; null допускается.
- deadlineEpochDay: Long — дата в формате LocalDate.toEpochDay().
- isCompleted: Boolean — состояние выполнения.
- priority: TaskPriority — LOW, MEDIUM или HIGH.

Удаление предмета не удаляет задачи: связь subjectId становится null.

### TaskPriority

- LOW — Низкий.
- MEDIUM — Средний.
- HIGH — Высокий.

Имена enum являются частью формата хранения. Не переименовывать их без миграции базы данных.

## Доступ к данным

Использовать StudentAssistantRepository:

- observeTasks()
- observeActiveTasks()
- observeCompletedTasks()
- observeSubjects()
- observeTasksBySubject(subjectId)
- observeTasksByDate(epochDay)
- observeTasksInDateRange(fromEpochDay, toEpochDay)
- addTask(task)
- updateTask(task)
- setTaskCompleted(taskId, completed)
- deleteTask(task)
- addSubject(name)
- updateSubject(subject)
- deleteSubject(subject)

Room Entity и DAO находятся в пакете com.example.studentassistant.data.

## Правила интеграции интерфейса

1. Не создавать альтернативную модель базы данных.
2. Для выбора предмета использовать SubjectEntity.id.
3. Для отображения названия предмета получать соответствующий SubjectEntity.
4. Приоритеты использовать из TaskPriority.
5. Даты преобразовывать через LocalDate.ofEpochDay(value) и LocalDate.toEpochDay().
6. Для операций ввода-вывода использовать корутины.
7. Не выполнять Room-запросы на главном потоке.
8. Не менять схему базы без согласования и миграции.

## Статус

Это начальная инфраструктура хранения второго модуля. Подключение Room к существующим экранам и миграция старой модели StudyTask выполняются отдельным этапом.
