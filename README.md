# Finance Management System - Система управления личными финансами

## Описание

Finance Management System - это консольное приложение для учета личных финансов с возможностью управления доходами, расходами, категориями и бюджетами. Приложение предоставляет удобный интерфейс для контроля финансового состояния и генерации отчетов.

## Быстрый старт

### Установка и запуск

**Требования:**
- Java 21 или выше
- Gradle 8.0 или выше
- H2 Database (встроенная)

**Сборка и запуск:**

```bash
# Клонирование репозитория
git clone https://github.com/Martell805/FinanceSystem
cd finance-system

# Сборка приложения
./gradlew build

# Запуск приложения
./gradlew bootRun

# Или запуск собранного JAR
java -jar build/libs/finance-system-0.0.1-SNAPSHOT.jar
```

**Проверка кода и форматирование:**
```bash
# Проверка стиля кода
./gradlew spotlessCheck

# Автоматическое форматирование
./gradlew spotlessApply
```

### Запуск тестов

```bash
# Запуск всех тестов
./gradlew test

# Запуск с CI (проверка стиля и тесты)
./gradlew build spotlessCheck
```

## Функциональность

### Основные возможности:
- **Регистрация и авторизация** пользователей
- **Добавление транзакций** (доходы/расходы) по категориям
- **Управление категориями** - создание, переименование
- **Установка бюджетов** по категориям расходов
- **Финансовые отчеты** - общие и по категориям
- **Контроль бюджета** - уведомления о превышении
- **Детальные отчеты по категориям** - просмотр всех транзакций в категории

### Типы операций:
- **Доходы** - положительные суммы
- **Расходы** - отрицательные суммы
- **Бюджеты** - лимиты расходов по категориям

## Архитектура

### Структура проекта:
```
src/main/java/ru/vovandiya/financesystem/
├── action/                 # Действия пользователя
│   ├── Action.java                    # Базовый интерфейс действий
│   ├── AnonymousAction.java           # Действия без авторизации
│   ├── AddTransactionAction.java      # Добавление транзакции
│   ├── ChangeCategoryNameAction.java  # Переименование категории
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

### Модель данных:

```
User (1) ←→ (N) Category (1) ←→ (N) Transaction
```

- **User** - пользователь системы с балансом
- **Category** - категория транзакций с бюджетом
- **Transaction** - финансовые операции с суммами

## Использование

### Анонимные действия (до входа в систему)

1. **Регистрация**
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
        6. Logout
        7. Exit

   Choose action: 1
   Category to add transaction: Food
   Amount (positive for income, negative for expense): -500
   Successfully created expense for Food: 500
   ```

2. **Установка бюджета**
   ```
   Choose action: 2
   Category to set budget: Food
   Budget: 1000
   Successfully changed budget of Food to 1000
   ```

3. **Просмотр общего отчета**
   ```
   Choose action: 4
   Full income: 0
   Income by category:
        No data
   Full expense: 500
   Budget by category:
        Food: 1000. Remains: 500
   ```

4. **Просмотр отчета по категории**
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

### Детальный отчет по категории (ShowCategoryReportAction)

Функция **"Show category report"** предоставляет детальную информацию по конкретной категории:

```
Category name: Food
Income: 1500
Expense: -800. Budget: 1000. Remains: 200
All transactions:
    income for Food: 1000
    expense for Food: 500
    income for Food: 500
    expense for Food: 300
```

**Особенности отчета по категории:**
- Показывает общие доходы и расходы по категории
- Отображает установленный бюджет и остаток
- Предупреждает о превышении бюджета: "You broke the budget!"
- Выводит список всех транзакций в категории
- Показывает сообщение "No data" если транзакций нет

### Примеры сценариев использования

**Сценарий 1: Учет заработной платы и расходов**
```
# Заработная плата
Category: Salary | Amount: 50000

# Расходы на питание
Category: Food | Amount: -8000 | Budget: 10000

# Коммунальные платежи
Category: Utilities | Amount: -5000 | Budget: 6000

# Транспорт
Category: Transport | Amount: -3000 | Budget: 4000
```

**Сценарий 2: Контроль бюджета с детальным отчетом**
```
# При превышении бюджета система уведомляет в отчете по категории:
"You broke the budget 10000 in category Food!"

# Детальный отчет покажет все транзакции:
Category name: Food
Income: 0
Expense: -12000. Budget: 10000. Remains: -2000. You broke the budget!
All transactions:
    expense for Food: 5000
    expense for Food: 4000
    expense for Food: 3000
```

## Технические детали

### Ключевые архитектурные решения

1. **Слоистая архитектура**
  - **CLI Layer**: `UserInputCLI` - обработка пользовательского ввода
  - **Action Layer**: Действия пользователя, разделенные на авторизованные и анонимные
  - **Service Layer**: `UserService`, `FinanceService` - бизнес-логика
  - **Repository Layer**: Spring Data JPA репозитории - работа с данными
  - **Entity Layer**: JPA сущности - модели данных

2. **Принцип разделения интерфейсов**
  - `Action` - базовый интерфейс для всех действий
  - `AnonymousAction` - действия доступные без авторизации

3. **Управление состоянием пользователя**
  - Статическое поле `currentUser` в `UserService`
  - Простая модель аутентификации через имя и пароль

4. **Транзакционность**
  - Использование `@Transactional` для операций изменения данных
  - Автоматическое обновление баланса пользователя

### Бизнес-логика

1. **Создание транзакции:**
  - Автоматическое создание категории при необходимости
  - Обновление баланса пользователя
  - Проверка бюджета и уведомления

2. **Управление бюджетами:**
  - Установка лимитов расходов по категориям
  - Автоматический расчет остатка бюджета
  - Уведомления о состоянии бюджета

3. **Генерация отчетов:**
  - **Общий отчет** - расчет общих доходов и расходов
  - **Отчет по категории** - детализация всех транзакций в категории
  - Отслеживание выполнения бюджетов

## Тестирование

### Структура тестов

```
src/test/java/ru/vovandiya/financesystem/
├── action/              # Тесты действий
│   ├── AddTransactionActionTest.java
│   ├── ChangeCategoryNameActionTest.java
│   ├── LoginActionTest.java
│   ├── LogoutActionTest.java
│   ├── RegisterActionTest.java
│   ├── SetBudgetActionTest.java
│   ├── ShowMyReportActionTest.java
│   ├── ShowCategoryReportActionTest.java
│   └── ExitActionTest.java
└── service/            # Тесты сервисов
    ├── FinanceServiceTest.java
    └── UserServiceTest.java
```

### Подход к тестированию

1. **Unit-тесты с Mockito**
  - Изоляция тестируемых компонентов
  - Мокирование зависимостей
  - Проверка взаимодействий между компонентами

2. **Тестирование пользовательского ввода**
  - Использование Reflection для доступа к private Scanner
  - Эмуляция пользовательского ввода через ByteArrayInputStream
  - Тестирование всех возможных сценариев ввода

3. **Покрытие основных сценариев**
  - Позитивные тесты (успешные операции)
  - Негативные тесты (ошибки ввода, исключения)
  - Граничные случаи

## Конфигурация

### Основные зависимости

```gradle
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
    compileOnly 'org.projectlombok:lombok'
    runtimeOnly 'com.h2database:h2'
    annotationProcessor 'org.projectlombok:lombok'
    testImplementation 'org.springframework.boot:spring-boot-starter-test'
}
```

### Форматирование кода

Проект использует Spotless с Google Java Format:
- Автоматическое форматирование кода
- Проверка стиля в CI
- Запрет wildcard imports

### CI/CD

GitHub Actions конфигурация включает:
- Сборку проекта
- Запуск тестов
- Проверку стиля кода
- Поддержку Java 21

## Разработка

### Создание новых действий

1. Реализовать интерфейс `Action` или `AnonymousAction`
2. Добавить зависимость через конструктор
3. Зарегистрировать как Spring Component
4. Написать unit-тесты
