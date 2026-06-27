# Teatr — информационная система театра

Веб-приложение для управления театром: спектакли, залы, сеансы, бронирования и пользователи с ролевым доступом.

| Часть | Стек |
|-------|------|
| Backend | Java 17, Spring Boot 3, PostgreSQL, JWT |
| Frontend | Vue 3, TypeScript, Vite, Pinia, Vue Router, Axios |
| Инфраструктура | Docker Compose (PostgreSQL + backend + frontend) |

---

## Структура репозитория

```
Teatr/
├── backend-spring/     # REST API (Spring Boot)
├── frontend/         # SPA (Vue 3 + TypeScript)
├── docker-compose.yml
└── README.md
```

### Frontend (FSD-подобная архитектура)

```
frontend/src/
├── app/          # точка входа, роутер, глобальные стили
├── pages/        # страницы маршрутов
├── widgets/      # AppShell, ToastHost
├── features/     # auth, admin-users
├── entities/     # play, hall, session, booking, stats
└── shared/       # api, ui, lib, types, stores
```

- Все компоненты и сторы — **Composition API** (`<script setup lang="ts">`, Pinia setup stores).
- HTTP — **axios-синглтон** (`shared/api/http-client.ts`) с auto-refresh JWT.
- API-роуты и запросы вынесены в `entities/*/api` и `features/*/api`.
- Состояние списков — в Pinia-сторах (`entities/*/model`, `features/*/model`).

---

## Запуск одной командой (Docker)

Нужен только **Docker Desktop**.

```bash
docker compose up -d --build
```

Первый запуск займёт несколько минут — соберутся образы backend и frontend.

| Сервис | URL |
|--------|-----|
| **Приложение (UI)** | http://localhost:8080 |
| **API напрямую** | http://localhost:8000/api |
| **Swagger** | http://localhost:8000/api/docs |
| **PostgreSQL** | `localhost:5433` |

После старта автоматически:
- поднимается PostgreSQL;
- запускается Spring Boot API;
- собирается и отдаётся Vue SPA через nginx (прокси `/api` → backend);
- создаётся admin и демо-данные (если `SEED_DEMO_DATA=true`).

**Вход:** `admin` / `admin12345`  
**Демо-пользователи** (после seed): пароль `password123`

Опционально — свой `.env` в корне:

```bash
cp .env.example .env
```

Полезные переменные:

| Переменная | По умолчанию | Описание |
|------------|--------------|----------|
| `FRONTEND_PORT` | `8080` | Порт UI |
| `BACKEND_PORT` | `8000` | Порт API |
| `SEED_DEMO_DATA` | `true` | Генерация тестовых данных при старте |
| `JWT_SECRET` | dev-значение | Секрет JWT (смени в production) |

Остановка:

```bash
docker compose down
```

Удалить БД и volumes:

```bash
docker compose down -v
```

Логи:

```bash
docker compose logs -f
```

---

## Локальная разработка (без Docker для app)

### Требования

| Инструмент | Версия |
|------------|--------|
| Java (JDK) | 17+ |
| Node.js | 18+ |
| Docker Desktop | только для PostgreSQL |
| Maven | идёт с проектом (`mvnw`) |

Проверка:

```bash
java -version
node -v
docker --version
```

### 1. Переменные окружения

```bash
cp backend-spring/.env.example backend-spring/.env
cp frontend/.env.example frontend/.env
```

По умолчанию backend слушает `http://127.0.0.1:8000`, frontend — `http://localhost:5173`.

### 2. Только база данных

```bash
docker compose up -d db
```

PostgreSQL на порту **5433** (логин/пароль/БД: `teatr` / `teatr` / `teatr`).

### 3. Backend

```bash
cd backend-spring
```

Windows — генерация тестовых данных и запуск:

```powershell
.\generate-data.bat --users 20 --halls 3 --plays 10 --sessions 30 --bookings 50 --clear
```

Linux/macOS:

```bash
chmod +x generate-data.sh
./generate-data.sh --users 20 --halls 3 --plays 10 --sessions 30 --bookings 50 --clear
```

Или вручную:

```bash
./mvnw spring-boot:run
```

API: `http://127.0.0.1:8000/api`

### 4. Frontend

В **отдельном** терминале:

```bash
cd frontend
npm install
npm run dev
```

Приложение: **http://localhost:5173**

---

## Первый вход

При старте backend создаёт администратора (если `INIT_ADMIN_ENABLED=true` в `.env`):

| Поле | Значение |
|------|----------|
| Логин | `admin` |
| Пароль | `admin12345` |

После генерации тестовых данных у остальных пользователей пароль: `password123`.

---

## Роли

| Роль | Права |
|------|-------|
| **spectator** | Просмотр каталога, свои бронирования |
| **cashier** | + все бронирования, подтверждение |
| **manager** | + CRUD спектаклей, залов, сеансов, отмена бронирований |
| **admin** | + управление пользователями, удаление бронирований |

---

## Скрипты frontend

```bash
npm run dev          # dev-сервер (порт 5173)
npm run build        # type-check + production-сборка
npm run type-check   # только проверка TypeScript
npm run preview      # просмотр production-сборки
```

---

## Переменные окружения

### `backend-spring/.env`

| Переменная | Описание | По умолчанию |
|------------|----------|--------------|
| `SERVER_PORT` | Порт API | `8000` |
| `POSTGRES_HOST` | Хост БД | `127.0.0.1` |
| `POSTGRES_PORT` | Порт БД | `5433` |
| `POSTGRES_DB` | Имя БД | `teatr` |
| `POSTGRES_USER` | Пользователь БД | `teatr` |
| `POSTGRES_PASSWORD` | Пароль БД | `teatr` |
| `JWT_SECRET` | Секрет для JWT | — |
| `INIT_ADMIN_USERNAME` | Логин admin при старте | `admin` |
| `INIT_ADMIN_PASSWORD` | Пароль admin при старте | `admin12345` |

### `frontend/.env`

| Переменная | Описание | По умолчанию |
|------------|----------|--------------|
| `VITE_API_BASE_URL` | Базовый URL API | `http://127.0.0.1:8000/api` |

---

## API (основные эндпоинты)

| Ресурс | Путь |
|--------|------|
| Авторизация | `/api/auth/login/`, `/api/auth/register/`, `/api/auth/me/` |
| Спектакли | `/api/plays/` |
| Залы | `/api/halls/` |
| Сеансы | `/api/sessions/` |
| Бронирования | `/api/bookings/` |
| Статистика | `/api/stats/` |
| Пользователи (admin) | `/api/admin/users/` |

Авторизация: `Authorization: Bearer <access_token>`.

---

## Подключение к БД (pgAdmin)

| Параметр | Значение |
|----------|----------|
| Host | `localhost` |
| Port | `5433` |
| Database | `teatr` |
| Username | `teatr` |
| Password | `teatr` |

Подробнее: `backend-spring/PGADMIN_CONNECTION.md`

---

## Остановка (локальная разработка)

Остановить frontend/backend — `Ctrl+C` в соответствующих терминалах.

Остановить БД:

```bash
docker compose down
```

Удалить данные БД:

```bash
docker compose down -v
```

---

## Разработка

### Алиасы импортов (frontend)

`@/` → `frontend/src/` (настроено в `vite.config.ts` и `tsconfig.json`).

### Добавление новой сущности (frontend)

1. `entities/<name>/types/` — интерфейсы.
2. `entities/<name>/api/routes.ts` — пути API.
3. `entities/<name>/api/<name>-api.ts` — HTTP-методы через `http`-синглтон.
4. `entities/<name>/model/<name>-store.ts` — Pinia store (Composition API).
5. `pages/<name>/ui/<Name>Page.vue` — страница.
6. Маршрут в `app/router/index.ts`.

---

## Лицензия

Учебный / заказной проект. Уточни условия использования у автора.
