**# Finance Management System

Система управления личными финансами с полным циклом учета доходов, расходов и контроля бюджетов.

## Содержание
- [Быстрый старт](#быстрый-старт)
- [Функциональность](#функциональность)
- [Архитектура](#архитектура)
- [Использование](#использование)
- [Технические детали](#технические-детали)
- [Тестирование](#тестирование)
- [Разработка](#разработка)

## Быстрый старт

### Требования
- Java 21 или выше
- Gradle 8.0 или выше
- H2 Database (встроенная)

### Установка и запуск

```bash
# Клонирование репозитория
git clone https://github.com/Martell805/FinanceSystem
cd finance-system

# Сборка приложения
./gradlew build

# Запуск приложения
./gradlew bootRun

# Запуск собранного JAR
java -jar build/libs/finance-system-0.0.1-SNAPSHOT.jar
```

### Проверка кода и тестирование

```bash
# Запуск всех тестов
./gradlew test

# Проверка стиля кода
./gradlew spotlessCheck

# Автоматическое форматирование
./gradlew spotlessApply

# Полная сборка с проверками
./gradlew build spotlessCheck
```

## Функциональность

### Основные возможности
- **Управление пользователями** - регистрация, авторизация, аутентификация
- **Учет транзакций** - добавление доходов (положительные суммы) и расходов (отрицательные суммы)
- **Категоризация** - организация транзакций по категориям
- **Бюджетирование** - установка лимитов расходов по категориям
- **Аналитика и отчетность** - общие отчеты и детализация по категориям
- **Управление категориями** - создание, переименование, удаление с каскадным удалением транзакций

### Типы операций
- **Доходы** - положительные суммы, увеличивают баланс
- **Расходы** - отрицательные суммы, уменьшают баланс
- **Бюджеты** - лимиты расходов по категориям с контролем превышения

## Архитектура

### Структура проекта
```
src/main/java/ru/vovandiya/financesystem/
├── action/                 # Пользовательские действия
│   ├── Action.java                    # Базовый интерфейс действий
│   ├── AnonymousAction.java           # Действия без авторизации
│   ├── AddTransactionAction.java      # Добавление транзакции
│   ├── ChangeCategoryNameAction.java  # Переименование категории
│   ├── DeleteCategoryAction.java      # Удаление категории
│   ├── LoginAction.java               # Вход в систему
│   ├── LogoutAction.java              # Выход из системы
│   ├── RegisterAction.java            # Регистрация
│   ├── SetBudgetAction.java           # Установка бюджета
│   ├── ShowMyReportAction.java        # Просмотр общего отчета
│   ├── ShowCategoryReportAction.java  # Просмотр отчета по категории
│   └── ExitAction.java                # Выход из приложения
├── cli/
│   └── UserInputCLI.java              # Основной CLI-интерфейс
├── entity/                # Сущности базы данных
│   ├── User.java                      # Пользователь
│   ├── Category.java                  # Категория транзакций
│   └── Transaction.java               # Транзакция
├── exception/             # Кастомные исключения
│   ├── ExitException.java             # Исключение для выхода
│   ├── CategoryNotFoundException.java # Категория не найдена
│   └── UserNotFoundException.java     # Пользователь не найден
├── repository/            # Репозитории Spring Data JPA
│   ├── UserRepository.java
│   ├── CategoryRepository.java
│   └── TransactionRepository.java
└── service/               # Бизнес-логика
    ├── UserService.java
    └── FinanceService.java
```

### Модель данных
```
User (1) ←→ (N) Category (1) ←→ (N) Transaction
```

**Сущности:**
- **User** - пользователь системы с балансом и списком категорий
- **Category** - категория транзакций с бюджетом и списком операций
- **Transaction** - финансовые операции с ссылкой на категорию

## Использование

### Анонимные действия

1. **Регистрация нового пользователя**
   ```
   =====================================
   Anonymous user
   Available actions:
        1. Register
        2. Login
        3. Exit

   Choose action: 1
   Enter your name: john
   Enter your password: secret123
   Hello john!
   ```

2. **Вход в систему**
   ```
   Choose action: 2
   Enter your name: john
   Enter your password: secret123
   Hello john!
   ```

### Действия авторизованного пользователя

1. **Добавление транзакции**
   ```
   =====================================
   Current user: john. Balance: 0
   Available actions:
        1. Add transaction
        2. Set budget
        3. Change category name
        4. Show my report
        5. Show category report
        6. Delete category
        7. Logout
        8. Exit

   Choose action: 1
   Category to add transaction: Food
   Amount (positive for income, negative for expense): -500
   Successfully created expense for Food: 500
   ```

2. **Установка бюджета для категории**
   ```
   Choose action: 2
   Category to set budget: Food
   Budget: 1000
   Successfully changed budget of Food to 1000
   ```

3. **Просмотр общего финансового отчета**
   ```
   Choose action: 4
   Full income: 0
   Income by category:
        No data
   Full expense: 500
   Budget by category:
        Food: 1000. Remains: 500
   ```

4. **Детальный отчет по категории**
   ```
   Choose action: 5
   Category name: Food
   Income: 0
   Expense: -500. Budget: 1000. Remains: 500
   All transactions:
        expense for Food: 500
   ```

5. **Переименование категории**
   ```
   Choose action: 3
   Category to change name: Food
   New name: Groceries
   Successfully changed name of Food to Groceries
   ```

6. **Удаление категории**
   ```
   Choose action: 6
   Category to delete: OldCategory
   Successfully deleted OldCategory
   ```

### Примеры рабочих сценариев

**Сценарий 1: Учет месячных финансов**
```
# Доходы
Категория: Salary | Сумма: 50000

# Расходы с бюджетами
Категория: Food | Сумма: -8000 | Бюджет: 10000
Категория: Utilities | Сумма: -5000 | Бюджет: 6000  
Категория: Transport | Сумма: -3000 | Бюджет: 4000
```

**Сценарий 2: Контроль бюджета с уведомлениями**
```
При добавлении расхода, если достигнуто 80% бюджета:
"You are close to reaching the budget 10000 in category Food!"

При полном использовании бюджета:
"You reached the budget 10000 in category Food!"

При превышении бюджета:
"You broke the budget 10000 in category Food!"
```

**Сценарий 3: Реорганизация категорий**
```
# Удаление устаревшей категории с автоматическим удалением транзакций
Category to delete: Entertainment
Successfully deleted Entertainment
```

## Технические детали

### Архитектурные решения

1. **Многослойная архитектура**
  - **CLI Layer**: Обработка пользовательского ввода и вывод
  - **Action Layer**: Пользовательские сценарии, разделенные по правам доступа
  - **Service Layer**: Бизнес-логика и правила предметной области
  - **Repository Layer**: Доступ к данным через Spring Data JPA
  - **Entity Layer**: Модель данных JPA

2. **Принципы проектирования**
  - Разделение интерфейсов Action и AnonymousAction
  - Инкапсуляция бизнес-логики в сервисах
  - Единая точка входа через UserInputCLI

3. **Управление состоянием**
  - Статическое поле currentUser для хранения сессии
  - Простая аутентификация по имени и паролю
  - Автоматическое обновление баланса пользователя

### Бизнес-логика

1. **Управление транзакциями**
  - Автоматическое создание категорий при первом использовании
  - Синхронное обновление баланса пользователя
  - Контроль бюджета с мгновенными уведомлениями

2. **Бюджетирование**
  - Установка лимитов расходов на уровне категорий
  - Автоматический расчет остатка бюджета
  - Многоуровневые уведомления о состоянии бюджета

3. **Отчетность**
  - **Общий отчет**: Сводка по всем категориям
  - **Отчет по категории**: Детализация транзакций с контролем бюджета
  - Интеллектуальные сообщения при отсутствии данных

4. **Управление категориями**
  - Безопасное удаление с каскадным удалением транзакций
  - Валидация существования категорий
  - Сохранение целостности данных

## Тестирование

### Структура тестов
```
src/test/java/ru/vovandiya/financesystem/
├── action/              # Тесты пользовательских сценариев
│   ├── AddTransactionActionTest.java
│   ├── ChangeCategoryNameActionTest.java
│   ├── DeleteCategoryActionTest.java
│   ├── LoginActionTest.java
│   ├── LogoutActionTest.java
│   ├── RegisterActionTest.java
│   ├── SetBudgetActionTest.java
│   ├── ShowMyReportActionTest.java
│   ├── ShowCategoryReportActionTest.java
│   └── ExitActionTest.java
└── service/            # Тесты бизнес-логики
    ├── FinanceServiceTest.java
    └── UserServiceTest.java
```

### Методология тестирования

1. **Модульное тестирование с Mockito**
  - Полная изоляция тестируемых компонентов
  - Мокирование всех внешних зависимостей
  - Проверка взаимодействий между компонентами

2. **Тестирование пользовательского ввода**
  - Эмуляция ввода через ByteArrayInputStream
  - Перехват вывода через ByteArrayOutputStream
  - Тестирование граничных случаев и ошибочных сценариев

3. **Покрытие сценариев**
  - Позитивные тесты успешных операций
  - Негативные тесты обработки ошибок
  - Тесты пограничных условий

## Разработка

### Создание новых функций

1. **Добавление нового действия**
  - Реализовать интерфейс Action или AnonymousAction
  - Внедрить зависимости через конструктор
  - Зарегистрировать как Spring Component
  - Написать комплекс unit-тестов

2. **Расширение бизнес-логики**
  - Добавить методы в соответствующий сервис
  - Обеспечить транзакционность через @Transactional
  - Реализовать обработку исключительных ситуаций

### Возможности для расширения

- **Экспорт данных** - выгрузка отчетов в CSV, PDF форматы
- **Иерархия категорий** - вложенная структура категорий
- **Планирование** - регулярные и запланированные транзакции
- **Мультивалютность** - поддержка разных валют
- **Визуализация** - графики и диаграммы для анализа
- **Фильтрация** - расширенные возможности фильтрации транзакций
- **Резервное копирование** - автоматическое сохранение данных

### Конфигурация сборки

```gradle
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
    compileOnly 'org.projectlombok:lombok'
    runtimeOnly 'com.h2database:h2'
    annotationProcessor 'org.projectlombok:lombok'
    testImplementation 'org.springframework.boot:spring-boot-starter-test'
}
```

### Интеграция с CI/CD

GitHub Actions обеспечивает:
- Автоматическую сборку проекта
- Запуск полного набора тестов
- Проверку соответствия код-стайлу
- Поддержку Java 21

## Заключение

Finance Management System предоставляет полнофункциональное решение для управления личными финансами с акцентом на простоту использования и мощные возможности анализа. Система демонстрирует лучшие практики разработки Spring Boot приложений и может служить основой для более сложных финансовых решений.
