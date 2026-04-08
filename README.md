# Сервис уведомлений

Сервис принимает события из Kafka и отправляет уведомления через нужный канал — email, SMS, push или webhook. Если отправить не получилось, сервис повторяет попытки с экспоненциальной задержкой. Когда попытки заканчиваются — сообщение уходит в DLQ. Есть ограничение количества отправок в минуту через Redis.

## Стек

- Java 17, Spring Boot 4.0.5, Maven
- PostgreSQL - хранение уведомлений и шаблонов
- Kafka - получение событий и DLQ
- Redis - rate limiting (скользящее окно)
- Flyway - миграции БД
- Mailpit - локальный SMTP для проверки email

## Как устроено

Kafka-консьюмер получает событие ичерез нужный канал. Если отправка упала — статус `FAILED`, назначается время следующей попытки. `RetryScheduler` по расписанию забирает такие записи и повторяет через `RetryService`. Когда попытки исчерпаны — статус `DLQ`.

```
Kafka → NotificationConsumer → NotificationService
                                    ├── TemplateRender
                                    ├── RateLimitService  
                                    └── ChannelRouter → EmailSender / SmsSender / PushSender / WebhookSender

RetryScheduler → RetryService
```

Статусы уведомления: `PENDING` -> `SENT` / `FAILED` / `RATE_LIMITED` / `DLQ`

## Запуск

Нужны Docker и Java 17.

```bash
docker compose up -d
```

Swagger: `http://localhost:8080/swagger-ui.html`

Mailpit (просмотр писем): `http://localhost:8025`

## API

### Уведомления

| Метод | Путь | Описание |
|-------|------|----------|
| `POST` | `/api/v1/notifications` | Отправить уведомление |
| `GET` | `/api/v1/notifications/{id}` | Получить по ID |
| `GET` | `/api/v1/notifications` | Список (с пагинацией) |

### Шаблоны

| Метод | Путь | Описание |
|-------|------|----------|
| `POST` | `/api/v1/templates` | Создать шаблон |
| `GET` | `/api/v1/templates/{id}` | Получить по ID |
| `PUT` | `/api/v1/templates/{id}` | Обновить |
| `DELETE` | `/api/v1/templates/{id}` | Удалить |
| `GET` | `/api/v1/templates` | Список (с пагинацией) |

### Пример запроса

```json
POST /api/v1/notifications
{
  "templateName": "welcome",
  "channel": "EMAIL",
  "recipient": "user@example.com",
  "priority": "HIGH",
  "maxRetries": 3,
  "variables": {
    "name": "Иван"
  }
}
```