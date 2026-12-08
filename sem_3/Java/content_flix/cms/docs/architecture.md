# Архитектура

Бэкенд — одно приложение Spring Boot. Снаружи два порта на `127.0.0.1`: API `8080` и actuator `8081`.

```mermaid
flowchart LR
    client[Клиент или Swagger]
    api[API 8080]
    security[Фильтр лимита и JWT]
    controllers[Контроллеры]
    services[Сервисы]
    postgres[(Postgres)]
    mongo[(MongoDB)]
    actuator[Actuator 8081]

    client --> api
    api --> security
    security --> controllers
    controllers --> services
    services --> postgres
    services --> mongo
    client --> actuator
```

Запрос на регистрацию или вход сначала проходит лимит: 10 запросов в минуту с одного адреса. Остальные запросы с заголовком `Authorization` проверяют подпись JWT, срок и коллекцию `revoked_tokens`.

Публично доступны регистрация, вход, чтение материалов и комментариев, Swagger, `/actuator/health` и `/actuator/prometheus`. Создание и изменение требуют вошедшего пользователя.

## Слои

Код в пакете `com.contentflix.cms`.

| Пакет | Роль |
| --- | --- |
| `config` | безопасность, JWT, лимит входа, OpenAPI, имена метрик |
| `user` | регистрация, вход, выход, текущий пользователь |
| `content` | статьи, видео, подкасты и их эпизоды |
| `comment` | комментарии и ответы |

Контроллер принимает HTTP и отдаёт его сервису. Сервис проверяет владельца и существование записи. Репозитории Spring Data не содержат своего SQL: JPA для Postgres, MongoRepository для комментариев и отозванных токенов.

Владелец статьи, видео и подкаста записывается в сервисе из текущего пользователя.

## Наблюдение

`/actuator/health` показывает состояние приложения. `/actuator/prometheus` отдаёт снимок метрик. Счётчик успешных комментариев называется `comments.created` и в выдаче Prometheus выглядит как `comments_created_total`.

Логи пишутся в консоль в JSON. При запуске через Docker их смотрят командой `docker compose logs -f app`.