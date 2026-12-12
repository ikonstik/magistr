# Добавление контента

API: http://localhost:8080. Swagger: http://localhost:8080/swagger-ui.html.

Чтение статей, видео и подкастов доступно без токена. Создание, изменение, удаление и добавление эпизодов требуют вход.

Поле `author` — подпись автора в материале. Владелец записи берётся из токена, в теле запроса его нет. Менять и удалять материал может только владелец. Чужой запрос возвращает `403`.

## Вход

`POST /api/auth/register` — ответ `201`.

```json
{
  "username": "anna",
  "email": "anna@example.com",
  "password": "password1"
}
```

Имя от 3 до 50 символов, пароль от 8 до 100. Повтор имени или почты возвращает `409`.

`POST /api/auth/login` — ответ `200`, в теле есть `token`.

```json
{
  "username": "anna",
  "password": "password1"
}
```

С одного адреса на регистрацию и вход вместе допускается 10 запросов в минуту. Дальше ответ `429`.

## Статья

`POST /api/articles` — ответ `201`. Запомните `id`.

```json
{
  "title": "Заметка",
  "text": "Текст статьи",
  "author": "Анна",
  "publishedAt": "2026-11-28"
}
```

`GET /api/articles` — страница статей. `GET /api/articles?author=Анна` — та же страница, только с этой подписью. `GET /api/articles/{id}` — одна статья. Нет записи — `404`.

`PUT /api/articles/{id}` меняет заголовок, текст, подпись и дату. Тело такое же, как при создании. `DELETE /api/articles/{id}` возвращает `204`.

Без токена создание возвращает `401`.

## Видео и эпизоды

`POST /api/videos` — ответ `201`.

```json
{
  "title": "Выпуск",
  "url": "https://example.com/video.mp4",
  "durationSeconds": 120,
  "author": "Анна"
}
```

`url` должен быть адресом, `durationSeconds` — положительное число. У видео есть собственный адрес. Эпизод — часть этого видео, а не отдельный сериал.

`POST /api/videos/{id}/episodes` — ответ `201`. Номер эпизода внутри одного видео не повторяется.

```json
{
  "title": "Начало",
  "url": "https://example.com/part1.mp4",
  "episodeNumber": 1
}
```

`GET /api/videos/{id}/episodes` возвращает эпизоды по номеру. Список и карточка: `GET /api/videos` и `GET /api/videos/{id}`. Фильтр по подписи: `?author=Анна`.

`PUT /api/videos/{id}` меняет заголовок, адрес, длительность и подпись. `DELETE /api/videos/{id}` удаляет видео вместе с эпизодами. Ответ `204`.

## Подкаст и эпизоды

`POST /api/podcasts` — ответ `201`.

```json
{
  "title": "Подкаст",
  "audioUrl": "https://example.com/audio.mp3",
  "author": "Анна"
}
```

`POST /api/podcasts/{id}/episodes` — ответ `201`. Номер эпизода внутри одного подкаста не повторяется.

```json
{
  "title": "Серия 1",
  "url": "https://example.com/episode1.mp3",
  "episodeNumber": 1
}
```

`GET /api/podcasts/{id}/episodes` возвращает эпизоды по номеру. `PUT /api/podcasts/{id}` меняет заголовок, адрес аудио и подпись. `DELETE /api/podcasts/{id}` удаляет подкаст вместе с эпизодами.

## Выход

`POST /api/auth/logout` с токеном. Ответ `204`. Тот же токен больше не принимается: закрытый запрос возвращает `401`.
