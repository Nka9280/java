# Система управления банковскими картами

Веб-приложение для управления банковскими картами с поддержкой ролей администратора и пользователя.

## Функциональность

### Администратор
- Создает, блокирует, активирует, удаляет карты
- Управляет пользователями
- Видит все карты и статистику

### Пользователь
- Просматривает свои карты (поиск + пагинация)
- Запрашивает блокировку карты
- Делает переводы между своими картами
- Смотрит баланс

## Технологии

- **Java 17+**
- **Spring Boot 3.3.3**
- **Spring Security + JWT**
- **Spring Data JPA**
- **PostgreSQL**
- **Liquibase** (миграции БД)
- **Thymeleaf** (веб-интерфейс)
- **Swagger UI** (API документация)
- **Docker Compose**

## Быстрый старт

### Предварительные требования
- Java 17+
- Maven 3.9+
- Docker + Docker Compose

### Запуск

```bash
# Запуск базы данных
docker compose up -d

# Запуск приложения
mvn spring-boot:run
```

Приложение будет доступно по адресу: `http://localhost:8080`

## Доступ к системе

### Веб-интерфейс
- **Главная страница**: `http://localhost:8080`
- **Вход**: `http://localhost:8080/login`
- **Регистрация**: `http://localhost:8080/register`

### API документация
- **Swagger UI**: `http://localhost:8080/swagger-ui`
- **OpenAPI**: `http://localhost:8080/v3/api-docs`

## Конфигурация

### База данных
- **URL**: `jdbc:postgresql://localhost:5432/bankcards`
- **Пользователь/пароль**: `bank` / `bank`

### Переменные окружения
Создайте файл `.env` на основе `env.example`:

```bash
# JWT секрет (минимум 32 символа)
JWT_SECRET=your_very_long_secret_key_minimum_32_characters

# Настройки базы данных
DB_URL=jdbc:postgresql://localhost:5432/bankcards
DB_USERNAME=bank
DB_PASSWORD=bank
```

## API Endpoints

### Аутентификация
- `POST /api/auth/register` - Регистрация пользователя
- `POST /api/auth/login` - Вход в систему

### Пользователи (ADMIN)
- `GET /api/users` - Список всех пользователей (ADMIN)
- `GET /api/users/{id}` - Получить пользователя по ID (ADMIN)
- `POST /api/users` - Создать пользователя (ADMIN)
- `DELETE /api/users/{id}` - Удалить пользователя (ADMIN)
- `PATCH /api/users/{id}/enable` - Активировать пользователя (ADMIN)
- `PATCH /api/users/{id}/disable` - Деактивировать пользователя (ADMIN)

### Карты
- `POST /api/cards` - Создание карты (USER/ADMIN)
- `GET /api/cards` - Список своих карт с поиском (USER)
- `GET /api/cards/all` - Список всех карт (ADMIN)
- `PATCH /api/cards/{id}/status` - Изменение статуса карты (ADMIN)
- `DELETE /api/cards/{id}` - Удаление карты (ADMIN)
- `POST /api/cards/{id}/request-block` - Запрос блокировки карты (USER)

### Переводы
- `POST /api/transfers` - Перевод между своими картами (USER)

## Безопасность

- **JWT токены** для API аутентификации
- **Форма входа** для веб-интерфейса
- **Роли**: ADMIN, USER
- **Шифрование** номеров карт (AES/GCM)
- **Маскирование** номеров карт в интерфейсе

## Тестирование

```bash
# Запуск всех тестов
mvn test

# Запуск только unit тестов
mvn -q -DskipITs test
```

## Миграции базы данных

Liquibase changelogs находятся в `src/main/resources/db/migration/`

## Архитектура

Проект следует принципам ООП и чистой архитектуры:

- **Entity** - JPA сущности
- **Repository** - Слой доступа к данным
- **Service** - Бизнес-логика
- **Controller** - REST API и веб-контроллеры
- **DTO** - Объекты передачи данных
- **Mapper** - Преобразование между Entity и DTO
- **Exception** - Обработка ошибок
- **Security** - Конфигурация безопасности
- **Util** - Вспомогательные утилиты

## Разработка

### Структура проекта
```
src/main/java/com/example/bankcards/
├── config/          # Конфигурация
├── constants/        # Константы приложения
├── controller/       # REST и веб контроллеры
├── dto/             # DTO классы
├── entity/          # JPA сущности
├── exception/       # Обработка исключений
├── mapper/          # Мапперы
├── repository/      # Репозитории
├── security/        # Безопасность
├── service/         # Сервисы
└── util/            # Утилиты
```

### Добавление новых функций
1. Создайте Entity в `entity/`
2. Добавьте Repository в `repository/`
3. Создайте DTO в `dto/`
4. Реализуйте Service в `service/`
5. Добавьте Controller в `controller/`
6. Создайте миграцию в `db/migration/`
7. Напишите тесты в `test/`
