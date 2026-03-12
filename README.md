# Bank Card Management System

Backend-приложение на Java (Spring Boot) для управления банковскими картами.

## Возможности

- **Создание и управление картами** — администратор создаёт, блокирует, активирует и удаляет карты
- **Просмотр карт** — пользователь видит свои карты с поиском и пагинацией
- **Переводы между своими картами** — пользователь может переводить средства между своими картами

## Технологии

- Java 17+
- Spring Boot 3.2
- Spring Security + JWT
- Spring Data JPA
- PostgreSQL
- Liquibase
- Docker
- Swagger (OpenAPI)

## Требования

- Java 17+
- Maven 3.6+
- Docker и Docker Compose (для локальной БД)

## Запуск

### 1. Запуск PostgreSQL

```bash
docker-compose up -d
```

PostgreSQL будет доступен на `localhost:5432`:
- База: `bankdb`
- Пользователь: `bankuser`
- Пароль: `bankpass`

### 2. Запуск приложения

```bash
mvn spring-boot:run
```

Приложение будет доступно на `http://localhost:8080`

### 3. Переменные окружения (опционально)

| Переменная    | Описание              | По умолчанию              |
|---------------|------------------------|---------------------------|
| DB_HOST       | Хост БД                | localhost                 |
| DB_PORT       | Порт БД                | 5432                      |
| DB_NAME       | Имя БД                 | bankdb                    |
| DB_USER       | Пользователь БД        | bankuser                  |
| DB_PASSWORD   | Пароль БД              | bankpass                  |
| JWT_SECRET    | Секрет для JWT (256+ символов) | (dev default)    |
| ENCRYPTION_KEY| Ключ шифрования карт   | (dev default)             |

### 4. Тестовые пользователи (создаются при первом запуске)

| Пользователь | Пароль   | Роль  |
|--------------|----------|-------|
| admin        | admin123 | ADMIN |
| user         | user123  | USER  |

## API

### Swagger UI

После запуска приложения: **http://localhost:8080/api/swagger-ui.html**

### Аутентификация

1. POST `/api/auth/login` — получить JWT токен
2. Добавить заголовок: `Authorization: Bearer <token>`

### Основные эндпоинты

- `POST /api/auth/login` — вход
- `GET /api/cards` — список карт (с фильтрами и пагинацией)
- `GET /api/cards/{id}` — получить карту
- `POST /api/cards` — создать карту (Admin)
- `POST /api/cards/{id}/block` — заблокировать карту
- `POST /api/cards/{id}/activate` — активировать карту (Admin)
- `DELETE /api/cards/{id}` — удалить карту (Admin)
- `POST /api/transfers` — перевод между своими картами
- `GET /api/admin/users` — список пользователей (Admin)
- `POST /api/admin/users` — создать пользователя (Admin)

## Тестирование

```bash
mvn test
```

## Сборка

```bash
mvn clean package
java -jar target/bank-cards-1.0.0.jar
```
