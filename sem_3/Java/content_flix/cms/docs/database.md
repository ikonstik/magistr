# Схема базы данных

## Postgres

```mermaid
erDiagram
    users ||--o{ articles : owns
    users ||--o{ videos : owns
    users ||--o{ podcasts : owns
    videos ||--o{ video_episodes : contains
    podcasts ||--o{ audio_episodes : contains

    users {
        bigint id PK
        varchar username UK
        varchar email UK
        varchar password
        varchar role
    }

    articles {
        bigint id PK
        varchar title
        text text
        varchar author
        date published_at
        bigint owner_id FK
    }

    videos {
        bigint id PK
        varchar title
        varchar url
        int duration_seconds
        varchar author
        bigint owner_id FK
    }

    podcasts {
        bigint id PK
        varchar title
        varchar audio_url
        varchar author
        bigint owner_id FK
    }

    video_episodes {
        bigint id PK
        varchar title
        varchar url
        int episode_number
        bigint video_id FK
    }

    audio_episodes {
        bigint id PK
        varchar title
        varchar url
        int episode_number
        bigint podcast_id FK
    }
```

`author` — подпись в материале. `owner_id` ссылается на `users.id` и определяет, кто может менять запись.

Пара `(video_id, episode_number)` уникальна. Пара `(podcast_id, episode_number)` уникальна. Удаление видео или подкаста удаляет его эпизоды.

Подключение с этого компьютера: `localhost:5433`, база `cms`. Внутри Docker приложение ходит на `postgres:5432`. Логин и пароль берутся из `.env`.

## MongoDB

База `cms`.

Коллекция `comments`:

| Поле | Смысл |
| --- | --- |
| `_id` | идентификатор комментария |
| `contentId` | `id` статьи, видео или подкаста в Postgres |
| `contentType` | `ARTICLE`, `VIDEO` или `PODCAST` |
| `authorId` | `users.id` |
| `authorUsername` | имя на момент записи |
| `text` | текст |
| `createdAt` | время создания |
| `replies` | ответы внутри документа: `id`, `authorId`, `authorUsername`, `text`, `createdAt` |
| `metadata` | произвольный объект, приходит из запроса |

Индекс `content_lookup` по `contentId` и `contentType`. Связи по внешнему ключу с Postgres нет: перед записью приложение проверяет, что материал существует.

Коллекция `revoked_tokens`:

| Поле | Смысл |
| --- | --- |
| `_id` | идентификатор JWT (`jti`) |
| `expiresAt` | срок токена, по нему документ удаляется |

Подключение с этого компьютера: `localhost:27017`, пользователь из `.env`, база аутентификации `admin`. Внутри Docker приложение ходит на `mongo:27017`.
