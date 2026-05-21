# DeTask — Система управления проектами

Десктоп-приложение на Java + JavaFX для управления командами и задачами.

## Требования

- **Java 11+** (рекомендуется Java 17 LTS)
- **Maven 3.8+**
- **PostgreSQL 13+** (опционально — без него используется встроенная H2)

## Быстрый старт

### 1. Клонировать / открыть проект

```
mvn clean install -DskipTests
```

### 2. Запустить приложение

```
mvn javafx:run
```

### 3. (Опционально) Настроить PostgreSQL

Создайте базу данных:
```sql
CREATE DATABASE detask;
```

В файле `src/main/java/com/detask/db/DatabaseManager.java` измените:
```java
private static final String PG_URL  = "jdbc:postgresql://localhost:5432/detask";
private static final String PG_USER = "postgres";
private static final String PG_PASS = "ваш_пароль";
```

Если PostgreSQL недоступен — приложение автоматически использует встроенную H2 (файл `detask_data.mv.db` в папке запуска).

### 4. (Опционально) Настроить отправку email

Запустите с параметрами JVM:
```
mvn javafx:run -Ddetask.smtp.host=smtp.gmail.com -Ddetask.smtp.port=587 \
    -Ddetask.smtp.user=your@gmail.com -Ddetask.smtp.pass=yourpassword
```

Без настройки SMTP письма просто логируются в консоль.

## Структура проекта

```
src/main/java/com/detask/
├── Main.java                    # Точка входа
├── db/
│   └── DatabaseManager.java     # Подключение к БД, инициализация схемы
├── model/
│   ├── Task.java
│   ├── Team.java
│   ├── Member.java
│   ├── Status.java
│   └── ReportEntry.java
├── dao/
│   ├── TaskDAO.java
│   ├── TeamDAO.java
│   ├── MemberDAO.java
│   ├── StatusDAO.java
│   └── ReportDAO.java
├── controller/
│   ├── StartPageController.java
│   ├── CreateTeamController.java
│   ├── ConnectTeamController.java
│   ├── MainBoardController.java
│   ├── CreateTaskController.java
│   ├── EditTaskController.java
│   ├── AddMemberController.java
│   ├── RemoveMemberController.java
│   ├── ViewMembersController.java
│   ├── ReportController.java
│   └── BoardRefreshable.java
└── util/
    ├── SessionContext.java
    ├── EmailService.java
    └── PasswordGenerator.java

src/main/resources/
├── fxml/
│   ├── StartPage.fxml
│   ├── CreateTeam.fxml
│   ├── ConnectTeam.fxml
│   ├── MainBoard.fxml
│   ├── CreateTask.fxml
│   ├── EditTask.fxml
│   ├── AddMember.fxml
│   ├── RemoveMember.fxml
│   ├── ViewMembers.fxml
│   └── Report.fxml
└── css/
    └── styles.css
```

## Роли и права

| Роль | Создать задачу | Редактировать задачу | Добавить участника | Удалить участника |
|------|:-:|:-:|:-:|:-:|
| Владелец продукта | ✓ | только свои | ✓ | ✓ |
| Скрам-мастер | ✓ | только свои | ✓ | ✓ |
| Разработчик / Тестировщик / Дизайнер / Аналитик | ✓ | только свои | ✗ | ✗ |

## Функционал

- Создание команды (владелец получает пароль)
- Вход в команду по названию + почта + пароль
- Доска задач с карточками (название, описание, исполнитель, даты, статус)
- Создание задач с выбором исполнителя и даты
- Изменение статуса задачи (только исполнитель)
- Добавление/удаление участников (только владелец/скрам-мастер)
- Просмотр участников команды
- Отчётность: таблица + столбчатая диаграмма по задачам каждого участника
- Кастомные статусы задач (через БД)
- Работа без интернета (локальная БД)
- Отправка email-уведомлений при добавлении участника
