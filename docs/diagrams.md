# Схемы приложения «Календарь задач»

## 1. Схема экранов и навигации (Этап 2)

```mermaid
flowchart LR
    MA["MainActivity\n(Toolbar + BottomNavigationView + FAB)"]
    CF["CalendarFragment\n(Вкладка «Календарь»:\nсетка месяца + задачи дня)"]
    TLF["TaskListFragment\n(Вкладка «Все задачи»:\nSearchView + сортировка)"]
    SD["SettingsDialogFragment\n(Выбор темы:\nСистемная / Светлая / Тёмная)"]
    AEA_NEW["AddEditTaskActivity\n(Режим создания:\nEXTRA_SELECTED_DATE)"]
    AEA_EDIT["AddEditTaskActivity\n(Режим редактирования:\nEXTRA_TASK_ID)"]

    MA -->|Вкладка 1| CF
    MA -->|Вкладка 2| TLF
    MA -->|Иконка настроек в Toolbar| SD
    MA -->|Нажатие FAB «+»| AEA_NEW
    CF -->|Клик по карточке задачи| AEA_EDIT
    TLF -->|Клик по карточке задачи| AEA_EDIT
```

---

## 2. Архитектура MVVM и направление потока данных (Этап 4)

```mermaid
flowchart TB
    subgraph View ["View (UI-слой)"]
        UI["MainActivity / CalendarFragment /\nTaskListFragment / AddEditTaskActivity"]
    end

    subgraph ViewModel ["ViewModel-слой"]
        VM["TaskViewModel\n(StateFlow + viewModelScope)"]
    end

    subgraph Model ["Model (Слой данных)"]
        REPO["TaskRepository\n(Dispatchers.IO)"]
        DAO["TaskDao\n(@Insert, @Update, @Delete, @Query)"]
        DB[("AppDatabase\n(Room / SQLite)")]
    end

    UI -- "События пользователя:\naddTask / updateTask / deleteTask /\nselectDate / setSearchQuery" --> VM
    VM -- "Вызовы suspend-методов" --> REPO
    REPO -- "CRUD-операции" --> DAO
    DAO -- "SQL-запросы" --> DB
    DB -. "Flow<List<Task>>\n(реактивные обновления)" .-> DAO
    DAO -. "Flow" .-> REPO
    REPO -. "StateFlow" .-> VM
    VM -. "collect в repeatOnLifecycle" .-> UI
```

---

## 3. Схема работы локальных уведомлений (Этап 7)

```mermaid
sequenceDiagram
    participant U as Пользователь
    participant VM as TaskViewModel
    participant DB as Room (AppDatabase)
    participant AS as AlarmScheduler
    participant AM as Android AlarmManager
    participant AR as TaskAlarmReceiver
    participant NH as NotificationHelper

    U->>VM: Сохранить задачу с датой и временем
    VM->>DB: insertTask / updateTask (Dispatchers.IO)
    DB-->>VM: Возвращён taskId
    VM->>AS: schedule(task)
    AS->>AM: setExactAndAllowWhileIdle(triggerAtMillis, PendingIntent)
    Note over AM: Ожидание наступления времени<br/>(даже если приложение закрыто)
    AM->>AR: onReceive(Intent с taskId, title, description)
    AR->>NH: showTaskNotification(...)
    NH-->>U: Показ уведомления в NotificationChannel
```
