# Календарь задач (TaskCalendar)

Android-приложение для планирования личных задач с календарным представлением, локальной базой данных Room, архитектурой MVVM, локальными напоминаниями и поддержкой тёмной темы.

Выполнено в рамках семестрового практического задания по мобильной разработке (Android, Kotlin).

## Возможности приложения

- **Календарное представление месяца:** собственная сетка календаря (Пн–Вс) на базе `RecyclerView` + `GridLayoutManager(7)`, переключение месяцев, кнопка «Сегодня», подсветка текущей и выбранной даты, точки-индикаторы под днями с задачами.
- **Список задач:** просмотр задач на выбранный день и общий список всех задач с отметкой выполнения (чекбокс + зачёркивание).
- **Полный CRUD:** создание, просмотр, редактирование (`AddEditTaskActivity`) с системными диалогами выбора даты (`DatePickerDialog`) и времени (`TimePickerDialog`), валидацией ввода и удалением (кнопка в форме или свайп `ItemTouchHelper` с диалогом подтверждения).
- **Локальное хранилище:** все данные хранятся на устройстве в SQLite через библиотеку **Room** (`@Entity`, `@Dao`, `AppDatabase`), без внешних серверов.
- **Локальные напоминания:** планирование точных уведомлений через `AlarmManager` + `BroadcastReceiver` + `NotificationChannel`, запрос разрешения `POST_NOTIFICATIONS` на Android 13+, отмена при удалении/выполнении и автоматическое восстановление после перезагрузки устройства (`BootReceiver`).
- **Поиск, сортировка и тема:** поиск в реальном времени через `SearchView`, сортировка (по дате, по алфавиту, сначала невыполненные), пустые состояния (empty states), переключение светлой/тёмной/системной темы с сохранением в `SharedPreferences`.

## Технологический стек

- **Язык:** Kotlin
- **Минимальная версия Android:** API 26 (Android 8.0+)
- **Целевая версия SDK:** API 36
- **UI:** XML-разметка, Material Design 3, ViewBinding, `ConstraintLayout`, `RecyclerView`, `CardView`, `BottomNavigationView`
- **Хранение данных:** Room (SQLite) + KSP, `SharedPreferences`
- **Архитектура:** MVVM (`Activity/Fragment → TaskViewModel → TaskRepository → TaskDao → Room`)
- **Асинхронность:** Kotlin Coroutines и `Flow` / `StateFlow`
- **Уведомления:** `NotificationChannel`, `NotificationCompat`, `AlarmManager`, `BroadcastReceiver`

## Структура проекта

```text
app/src/main/java/ru/university/taskcalendar/
├── TaskCalendarApp.kt                 # Application: инициализация Room, темы и NotificationChannel
├── data/
│   ├── Task.kt                        # @Entity таблица tasks
│   ├── TaskDao.kt                     # @Dao SQL-запросы и CRUD
│   ├── AppDatabase.kt                 # RoomDatabase (синглтон)
│   ├── TaskRepository.kt              # Слой Repository
│   └── ThemePreferences.kt            # Хранение выбранной темы в SharedPreferences
├── notification/
│   ├── NotificationHelper.kt          # Создание канала и показ уведомлений
│   ├── AlarmScheduler.kt              # Планирование/отмена будильников в AlarmManager
│   ├── TaskAlarmReceiver.kt           # BroadcastReceiver для срабатывания напоминания
│   └── BootReceiver.kt                # Восстановление будильников после перезагрузки
├── ui/
│   ├── MainActivity.kt                # Главный экран: Toolbar, BottomNavigationView, FAB
│   ├── AddEditTaskActivity.kt         # Экран создания и редактирования задачи
│   ├── SettingsDialogFragment.kt      # Диалог выбора светлой/тёмной/системной темы
│   ├── SwipeToDeleteHelper.kt         # ItemTouchHelper для свайпа с подтверждением
│   ├── adapter/TaskAdapter.kt         # RecyclerView ListAdapter с DiffUtil
│   ├── calendar/
│   │   ├── CalendarDay.kt             # Модель ячейки календаря
│   │   ├── CalendarAdapter.kt         # Адаптер сетки месяца
│   │   └── CalendarFragment.kt        # Вкладка «Календарь»
│   ├── list/TaskListFragment.kt       # Вкладка «Все задачи» (SearchView + сортировка)
│   └── viewmodel/
│       ├── TaskSortOrder.kt           # Режимы сортировки
│       └── TaskViewModel.kt           # ViewModel + StateFlow + Factory
└── util/
    ├── DateUtils.kt                   # Форматирование дат ISO yyyy-MM-dd и времени HH:mm
    ├── CalendarUtils.kt               # Построение сетки месяца (Пн–Вс)
    └── TaskFilterUtils.kt             # Фильтрация и сортировка задач
```

## Сборка и запуск

1. Откройте папку `TaskCalendar` в **Android Studio**.
2. Убедитесь, что в `local.properties` указан путь к Android SDK (например, `sdk.dir=C\:\\Android\\Sdk`).
3. Выберите эмулятор (рекомендуется Android 13/14, API 33–34) или подключённое устройство и нажмите **Run**.

Сборка и запуск юнит-тестов из командной строки:

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest
```

## Документация и материалы к защите

- [Схемы экранов и архитектуры MVVM](docs/diagrams.md)
- [Шпаргалка к устной защите и код-ревью](docs/defense_guide.md)
