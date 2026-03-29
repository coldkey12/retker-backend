# Retker Backend

REST API для платформы ранжирования заявок на сельскохозяйственные субсидии.

## Технологический стек

| Компонент          | Технология                    |
|--------------------|-------------------------------|
| Язык               | Java 21                       |
| Фреймворк          | Spring Boot 4.0.5             |
| Безопасность       | Spring Security, JWT (JJWT 0.12.6) |
| Данные             | Spring Data JPA, Hibernate    |
| СУБД               | PostgreSQL 17                 |
| Валидация          | Jakarta Bean Validation       |
| Утилиты            | Lombok                        |
| Контейнеризация    | Docker (multi-stage build)    |

## Архитектура

Пакетная структура проекта:

```
kz.retker.api
├── config/                  # SecurityConfig, DataSeeder
├── controller/              # REST-контроллеры (Auth, Applicant, Application, Scoring, Analytics)
├── dto/                     # Объекты передачи данных (Request/Response)
├── exception/               # GlobalExceptionHandler, ResourceNotFoundException
├── models/                  # JPA-сущности и перечисления
├── repository/              # Spring Data JPA репозитории, спецификации
├── security/                # JwtTokenProvider, JwtAuthenticationFilter
└── service/
    ├── scoring/             # ScoringEngine (интерфейс), WeightedScoringEngine, MockScoringEngine
    ├── AuthService
    ├── ApplicantService
    ├── ApplicationService
    ├── ScoringService
    ├── AnalyticsService
    └── UserDetailsServiceImpl
```

## Модель данных

### User

| Поле       | Тип            | Ограничения          |
|------------|----------------|----------------------|
| id         | Long           | PK, auto-generated   |
| username   | String         | NOT NULL, UNIQUE     |
| password   | String         | NOT NULL (BCrypt)    |
| fullName   | String         | NOT NULL             |
| role       | Role (enum)    | NOT NULL, default ANALYST |
| createdAt  | LocalDateTime  | NOT NULL             |

Роли: `ANALYST`, `COMMITTEE_MEMBER`, `ADMIN`.

### Applicant

| Поле                          | Тип           | Описание                             |
|-------------------------------|---------------|--------------------------------------|
| id                            | Long          | PK                                   |
| businessName                  | String        | Наименование хозяйства              |
| iin                           | String(12)    | ИИН, уникальный                     |
| region                        | String        | Регион                               |
| district                      | String        | Район (опционально)                 |
| farmType                      | FarmType      | CROP, LIVESTOCK, MIXED, OTHER        |
| landAreaHectares              | Double        | Площадь земли (га)                  |
| yearsInOperation              | Integer       | Стаж работы (лет)                   |
| employeeCount                 | Integer       | Количество работников               |
| annualRevenue                 | Double        | Годовой доход (KZT)                 |
| livestockCount                | Integer       | Поголовье скота                     |
| cropYieldTonnes               | Double        | Урожайность (тонн)                  |
| hasIrrigation                 | Boolean       | Наличие орошения                    |
| modernEquipmentCount          | Integer       | Современная техника (ед.)           |
| previousSubsidyCount          | Integer       | Количество прошлых субсидий         |
| previousSubsidyTotalAmount    | Double        | Общая сумма прошлых субсидий        |
| previousSubsidyRepaymentRate  | Double        | Доля возврата (0.0-1.0)            |
| outstandingDebtAmount         | Double        | Текущая задолженность               |
| complianceViolationCount      | Integer       | Количество нарушений                |
| organicCertified              | Boolean       | Органическая сертификация           |
| exportCapable                 | Boolean       | Экспортный потенциал                |
| contactEmail                  | String        | Email                                |
| contactPhone                  | String        | Телефон                              |

### SubsidyApplication

| Поле            | Тип                | Описание                          |
|-----------------|--------------------|------------------------------------|
| id              | Long               | PK                                 |
| applicant       | Applicant (FK)     | Заявитель                          |
| programName     | String             | Наименование программы             |
| requestedAmount | Double             | Запрашиваемая сумма                |
| purpose         | String (TEXT)      | Цель                               |
| plannedUsage    | String (TEXT)      | Планируемое использование          |
| status          | ApplicationStatus  | Статус заявки                      |
| scoringResult   | ScoringResult      | Результат оценки (1:1)            |
| submittedAt     | LocalDateTime      | Дата подачи                        |
| reviewedAt      | LocalDateTime      | Дата рассмотрения                  |

Статусы: `PENDING`, `UNDER_REVIEW`, `SCORED`, `SHORTLISTED`, `APPROVED`, `REJECTED`.

### ScoringResult

| Поле           | Тип                   | Описание                        |
|----------------|-----------------------|----------------------------------|
| id             | Long                  | PK                               |
| application    | SubsidyApplication (FK) | Связанная заявка (1:1, UNIQUE) |
| totalScore     | Double                | Итоговый балл (0-100)           |
| rank           | Integer               | Позиция в рейтинге              |
| recommendation | Recommendation        | Рекомендация                     |
| modelVersion   | String                | Версия модели скоринга          |
| summary        | String (TEXT)         | Текстовое резюме                |
| breakdowns     | List<ScoreBreakdown>  | Детализация по критериям        |
| scoredAt       | LocalDateTime         | Дата оценки                      |

Рекомендации: `HIGHLY_RECOMMENDED` (>=80), `RECOMMENDED` (>=60), `NEUTRAL` (>=40), `NOT_RECOMMENDED` (<40).

### ScoreBreakdown

| Поле                  | Тип           | Описание                           |
|-----------------------|---------------|------------------------------------|
| id                    | Long          | PK                                 |
| scoringResult         | ScoringResult (FK) | Родительский результат         |
| criterionName         | String        | Название критерия                  |
| weight                | Double        | Весовой коэффициент                |
| rawValue              | Double        | Исходное значение                  |
| normalizedScore       | Double        | Нормализованная оценка (0-100)    |
| weightedContribution  | Double        | Взвешенный вклад в итоговый балл  |
| explanation           | String (TEXT) | Пояснение                          |

## Scoring Engine

Реализован паттерн Strategy. Интерфейс `ScoringEngine` определяет контракт; основная реализация -- `WeightedScoringEngine` (профиль `!test`), тестовая -- `MockScoringEngine`.

### Таблица критериев (WeightedScoringEngine v1.0.0)

| Критерий                | Вес  | Описание                                              |
|-------------------------|------|-------------------------------------------------------|
| LAND_AREA               | 12%  | Площадь земельного участка (га)                      |
| YEARS_IN_OPERATION      | 10%  | Стаж хозяйственной деятельности                     |
| FINANCIAL_HEALTH        | 15%  | Финансовое состояние (доход/га)                      |
| EMPLOYEE_COUNT          | 8%   | Количество сотрудников                               |
| SUBSIDY_HISTORY         | 15%  | История субсидирования и возврата средств            |
| COMPLIANCE              | 10%  | Соблюдение нормативных требований                    |
| PRODUCTION_EFFICIENCY   | 10%  | Производственная эффективность (урожайность/поголовье)|
| MODERNIZATION           | 10%  | Модернизация (техника, орошение, сертификация, экспорт)|
| DEBT_RATIO              | 10%  | Долговая нагрузка (долг/доход)                       |

Каждый критерий нормализуется в шкалу 0-100 по нелинейным пороговым функциям, после чего умножается на весовой коэффициент. Итоговый балл -- сумма взвешенных вкладов.

## API Endpoints

Базовый путь: `/api/v1`

### Аутентификация

| Метод | Путь                  | Описание             |
|-------|-----------------------|----------------------|
| POST  | `/auth/register`      | Регистрация          |
| POST  | `/auth/login`         | Вход (получение JWT) |

### Заявители (Applicants)

| Метод  | Путь                          | Описание                         |
|--------|-------------------------------|----------------------------------|
| GET    | `/applicants`                 | Список заявителей (пагинация)   |
| GET    | `/applicants/{id}`            | Заявитель по ID                  |
| GET    | `/applicants/by-region`       | Фильтр по региону (?region=)    |
| GET    | `/applicants/regions`         | Список всех регионов             |
| POST   | `/applicants`                 | Создание заявителя               |
| PUT    | `/applicants/{id}`            | Обновление заявителя             |
| DELETE | `/applicants/{id}`            | Удаление заявителя               |

### Заявки (Applications)

| Метод  | Путь                                   | Описание                              |
|--------|----------------------------------------|---------------------------------------|
| GET    | `/applications`                        | Список заявок (пагинация)            |
| GET    | `/applications/{id}`                   | Заявка по ID                          |
| GET    | `/applications/by-status`              | Фильтр по статусу (?status=)         |
| GET    | `/applications/by-applicant/{id}`      | Заявки конкретного заявителя          |
| POST   | `/applications`                        | Создание заявки                       |
| PATCH  | `/applications/{id}/status`            | Обновление статуса (?status=)        |
| DELETE | `/applications/{id}`                   | Удаление заявки                       |

### Скоринг (Scoring)

| Метод | Путь                                    | Описание                                |
|-------|-----------------------------------------|-----------------------------------------|
| POST  | `/scoring/applications/{applicationId}` | Оценить одну заявку                     |
| POST  | `/scoring/batch`                        | Оценить все заявки со статусом PENDING  |
| POST  | `/scoring/shortlist`                    | Сформировать шорт-лист                  |
| GET   | `/scoring/ranking`                      | Ранжированный список с фильтрами       |

#### Параметры ранжирования (`GET /scoring/ranking`)

| Параметр        | Тип     | Описание                                |
|-----------------|---------|-----------------------------------------|
| region          | String  | Фильтр по региону                       |
| farmType        | String  | Фильтр по типу хозяйства (CROP, LIVESTOCK, MIXED, OTHER) |
| programName     | String  | Фильтр по программе субсидирования     |
| recommendation  | String  | Фильтр по рекомендации (HIGHLY_RECOMMENDED, RECOMMENDED, NEUTRAL, NOT_RECOMMENDED) |
| minScore        | Double  | Минимальный балл                        |
| maxScore        | Double  | Максимальный балл                       |
| minLandArea     | Double  | Минимальная площадь (га)               |
| maxLandArea     | Double  | Максимальная площадь (га)              |
| minYears        | Integer | Минимальный стаж (лет)                 |
| maxYears        | Integer | Максимальный стаж (лет)               |
| minRevenue      | Double  | Минимальный годовой доход              |
| maxRevenue      | Double  | Максимальный годовой доход             |
| sortBy          | String  | Поле сортировки                         |
| sortDirection   | String  | Направление (ASC / DESC)               |

#### Параметры шорт-листа (`POST /scoring/shortlist`)

| Параметр | Тип     | По умолчанию | Описание                  |
|----------|---------|--------------|---------------------------|
| limit    | int     | 50           | Максимальное количество   |
| minScore | Double  | --           | Минимальный порог балла   |

### Аналитика (Analytics)

| Метод | Путь                            | Описание                              |
|-------|---------------------------------|---------------------------------------|
| GET   | `/analytics`                    | Полная аналитическая сводка           |
| GET   | `/analytics/overview`           | Общий обзор                           |
| GET   | `/analytics/regions`            | Статистика по регионам                |
| GET   | `/analytics/farm-types`         | Статистика по типам хозяйств         |
| GET   | `/analytics/score-histogram`    | Гистограмма распределения баллов     |
| GET   | `/analytics/recommendations`    | Статистика по рекомендациям          |
| GET   | `/analytics/criteria`           | Средние значения по критериям        |
| GET   | `/analytics/status`             | Распределение по статусам заявок     |

### Actuator

| Метод | Путь                    | Описание          |
|-------|-------------------------|--------------------|
| GET   | `/actuator/health`      | Проверка состояния |
| GET   | `/actuator/info`        | Информация         |

## Переменные окружения

Создайте файл `.env` на основе `.env.example`:

| Переменная             | По умолчанию           | Описание                              |
|------------------------|------------------------|---------------------------------------|
| `DB_HOST`              | `localhost`            | Хост PostgreSQL                       |
| `DB_PORT`              | `5432`                 | Порт PostgreSQL                       |
| `DB_NAME`              | `subsidy_scoring`      | Имя базы данных                       |
| `DB_USERNAME`          | `postgres`             | Пользователь БД                       |
| `DB_PASSWORD`          | `postgres`             | Пароль БД                             |
| `JWT_SECRET`           | --                     | Base64-ключ для подписи JWT (HMAC-SHA256) |
| `JWT_EXPIRATION`       | `86400000`             | Время жизни токена (мс), по умолчанию 24 часа |
| `SERVER_PORT`          | `8080`                 | Порт приложения                       |
| `SPRING_PROFILES_ACTIVE` | `test`               | Активный профиль Spring               |

## Запуск

### Docker Compose (рекомендуемый)

Из корня монорепозитория:

```bash
docker compose up -d
```

Будут запущены:
- PostgreSQL 17 (порт 5432)
- API-сервер (порт 8080)

### Локальная разработка

Требования: Java 21, PostgreSQL 17 (запущенный экземпляр).

```bash
# Установить переменные окружения или создать .env
export DB_HOST=localhost DB_PORT=5432 DB_NAME=subsidy_scoring
export DB_USERNAME=postgres DB_PASSWORD=postgres
export JWT_SECRET=<ваш-base64-ключ>
export SPRING_PROFILES_ACTIVE=default

# Запуск
./mvnw spring-boot:run

# Сборка JAR
./mvnw package -DskipTests
java -jar target/*.jar
```

### Docker (standalone)

```bash
docker build -t retker-backend .
docker run -p 8080:8080 \
  -e DB_HOST=host.docker.internal \
  -e DB_PASSWORD=postgres \
  -e JWT_SECRET=<ваш-base64-ключ> \
  retker-backend
```

Схема базы данных создается автоматически при запуске (Hibernate `ddl-auto: update`).
