# ТЗ: Услуги филиала, кастомные услуги мастера, привязки мастера к филиалам

**Версия:** 1.2
**Статус:** готово к разработке
**Скоуп:** модель данных + API каталога и управления услугами/привязками + правила видимости
**Вне скоупа:** бронирование (следующий этап), UI, отправка уведомлений, отчёты

---

## Содержание

1. [Скоуп](#1-скоуп)
2. [Термины](#2-термины)
3. [Модель данных](#3-модель-данных)
4. [Бизнес-правила](#4-бизнес-правила)
5. [API](#5-api)
6. [Ошибки](#6-ошибки)
7. [Критерии приёмки](#7-критерии-приёмки)
8. [Отложено](#8-отложено)

---

## 1. Скоуп

**Реализуем:**
- каталог дефолтных услуг филиала;
- кастомные услуги мастера на основе дефолтных (переопределение цены и длительности);
- привязку мастера к филиалам (many-to-many);
- видимость услуг и мастеров для клиента.

**Не реализуем (но закладываем точки расширения):**
- бронирование (следующий этап);
- UI;
- отправка уведомлений;
- отчёты.

---

## 2. Термины

| Термин | Значение |
|---|---|
| **Branch** | Филиал, у него свой прайс |
| **DefaultService** | Дефолтная услуга филиала. «Витрина» |
| **Master** | Сотрудник |
| **MasterBranch** | Привязка мастера к филиалу (many-to-many), с `is_primary` и `active` |
| **MasterService** | Кастомная услуга мастера на основе дефолтной. Хранит свою цену и длительность |

---

## 3. Модель данных

### `branch`
- `id` — PK
- `name`
- `active` — `BOOLEAN NOT NULL DEFAULT TRUE`

### `default_service`
- `id` — PK
- `branch_id` — FK → `branch.id`
- `name`
- `base_price` — `NUMERIC(10,2) NOT NULL CHECK (> 0)`
- `base_duration_minutes` — `INTEGER NOT NULL CHECK (> 0)`
- `active` — `BOOLEAN NOT NULL DEFAULT TRUE`

### `master`
- `id` — PK
- `name`
- `active` — `BOOLEAN NOT NULL DEFAULT TRUE`
- ⚠️ **`branch_id` отсутствует.** Филиалы мастера — только через `master_branch`

### `master_branch` 🆕
- `id` — PK
- `master_id` — FK → `master.id`
- `branch_id` — FK → `branch.id`
- `is_primary` — `BOOLEAN NOT NULL DEFAULT FALSE`
- `active` — `BOOLEAN NOT NULL DEFAULT TRUE`
- `valid_from` — `DATE`, nullable
- `valid_to` — `DATE`, nullable
- `created_at`, `updated_at` — `TIMESTAMP NOT NULL DEFAULT now()`

**Ограничения:**
- `UNIQUE (master_id, branch_id)`
- **Частичный unique index:** `UNIQUE (master_id) WHERE is_primary = true`
- `valid_from <= valid_to`, если оба заданы

### `master_service`
- `id` — PK
- `master_id` — FK → `master.id`
- `default_service_id` — FK → `default_service.id`
- `price` — `NUMERIC(10,2) NOT NULL CHECK (> 0)`
- `duration_minutes` — `INTEGER NOT NULL CHECK (> 0)`
- `created_at`, `updated_at` — `TIMESTAMP NOT NULL DEFAULT now()`

**Ограничения:**
- `UNIQUE (master_id, default_service_id)`
- ⚠️ **`branch_id` отсутствует** (филиал выводится через `default_service.branch_id`)
- ⚠️ **`active` отсутствует** (видимость — вычисляемая, см. BR-9)

### Hibernate-связи
- `MasterBranch @ManyToOne Master` + `@JoinColumn(name = "master_id")`
- `MasterBranch @ManyToOne Branch` + `@JoinColumn(name = "branch_id")`
- `MasterService @ManyToOne Master` + `@JoinColumn(name = "master_id")`
- `MasterService @ManyToOne DefaultService` + `@JoinColumn(name = "default_service_id")`
- `DefaultService @ManyToOne Branch` + `@JoinColumn(name = "branch_id")`

⚠️ **Коллекций `@OneToMany` / `@ManyToMany` на «одной» стороне нет.** Все запросы — через репозитории.

---

## 4. Бизнес-правила

### 4.1. Витрина и каталог

| ID | Правило |
|---|---|
| **BR-1** | Клиенту показываются только активные `default_service` выбранного филиала |
| **BR-9** | `master_service` видна клиенту, только если: `default_service.active = true` **И** `master.active = true` **И** существует `master_branch` с `active = true` для `(master_id, default_service.branch_id)`. Видимость — **вычисляемая**, отдельного поля нет |
| **BR-12** | Реактивация `default_service` автоматически возвращает связанные `master_service` в каталог — ручных действий не требуется |

### 4.2. Создание и редактирование `master_service`

| ID | Правило |
|---|---|
| **BR-2** | Мастер может создать `master_service` только на `default_service`, чей филиал входит в активные привязки мастера. Иначе → `400` |
| **BR-7** | Нельзя создать две `master_service` с одинаковыми `(master_id, default_service_id)` → `409` |
| **BR-10** | Нельзя создать `master_service` на неактивную `default_service` → `400` |
| **BR-14** | Обновление `price` / `duration_minutes` в скрытой `master_service` разрешено |

### 4.3. Snapshot цены/длительности

| ID | Правило |
|---|---|
| **BR-3** | Изменение `default_service.base_price` / `base_duration_minutes` не меняет `master_service.price` / `duration_minutes` |
| **BR-4** | Мастер/владелец может вручную обновить `master_service.price` и `duration_minutes` |

### 4.4. Отображение мастеров

| ID | Правило |
|---|---|
| **BR-6** | Клиент видит мастера для выбранной услуги, только если: мастер активен **И** есть активная `master_branch` для филиала этой услуги **И** у мастера есть `master_service` на эту услугу |
| **BR-29** | `is_primary` на видимость не влияет. Только для отчётов/UI/сортировок |

### 4.5. `master_branch`

| ID | Правило |
|---|---|
| **BR-24** | У мастера не более одной `master_branch` с `is_primary = true` |
| **BR-25** | Первая привязка мастера создаётся с `is_primary = true` автоматически |
| **BR-26** | Смена основной привязки (`PATCH { isPrimary: true }`) атомарно снимает флаг со всех остальных привязок мастера |
| **BR-28** | ⚠️ **Жёсткое правило:** нельзя остаться без основной привязки.<br>• `PATCH { isPrimary: false }` на единственной основной → `400`<br>• `PATCH { active: false }` на основной → `400`, если у мастера нет другой активной привязки. В этом случае клиент обязан передать `newPrimaryBranchId` в том же запросе |
| **BR-15** | «Мастер временно в другом филиале» = создать/активировать `master_branch` для нового филиала. Возврат = `active = false` для этого филиала. `master_service` не удаляются и при повторной активации снова доступны |

---

## 5. API

### 5.1. Каталог (клиент)

| Метод | Путь | Описание |
|---|---|---|
| `GET` | `/branches` | Активные филиалы. **Новое:** нужен фронту, чтобы начать сценарий «через филиал» |
| `GET` | `/branches/{branchId}/services` | Активные `default_service` филиала (BR-1) |
| `GET` | `/branches/{branchId}/services/{defaultServiceId}/masters` | Активные мастера филиала с настроенной `master_service` на эту услугу (BR-6 + BR-9) |
| `GET` | `/branches/{branchId}/masters` | Активные мастера филиала. **Новое:** нужен фронту, чтобы начать сценарий «через мастера» |
| `GET` | `/masters/{masterId}/branches` | **Только активные** привязки мастера |
| `GET` | `/masters/{masterId}/services?branchId=...` | **Только видимые** кастомные услуги (BR-9). `branchId` опционален. Без флага `visible` |

### 5.2. Админка / мастер

| Метод | Путь | Описание |
|---|---|---|
| `GET` | `/admin/masters/{masterId}/services` | **Все** `master_service`, включая скрытые, с флагом `visible: boolean` |
| `POST` | `/masters/{masterId}/services` | Body: `{ defaultServiceId, price, durationMinutes }`. Валидации: BR-2, BR-7, BR-10 |
| `PATCH` | `/master-services/{id}` | Body: `{ price?, durationMinutes? }` |
| `GET` | `/admin/masters/{masterId}/branches` | Все привязки, включая неактивные |
| `POST` | `/masters/{masterId}/branches` | Body: `{ branchId, validFrom?, validTo? }`. Первая привязка → `is_primary = true` |
| `PATCH` | `/master-branches/{id}` | Body: `{ active?, isPrimary?, newPrimaryBranchId? }`.<br>• `isPrimary: true` → атомарная смена основной (BR-26)<br>• `active: false` на основной → требует `newPrimaryBranchId` (BR-28)<br>• `active: false` (не основная) → просто деактивация |

### 5.3. Разделение контекстов

⚠️ Админский и клиентский эндпоинты `/masters/{id}/services` — **разные пути** (`/admin/...` vs без префикса). Не смешиваем поведение по роли в одном эндпоинте.

---

## 6. Ошибки

| Ситуация | Код |
|---|---|
| `master_service` на чужой филиал | `400` |
| `master_service` на неактивную `default_service` | `400` |
| Дубликат `(master_id, default_service_id)` | `409` |
| `price <= 0` или `duration_minutes <= 0` | `400` |
| `isPrimary: false` на единственной основной | `400` |
| `active: false` на основной без `newPrimaryBranchId` и без другой активной привязки | `400` |

---

## 7. Критерии приёмки

1. Клиент видит только активные услуги из прайса филиала.
2. Мастер не может создать `master_service` на услугу чужого филиала.
3. `master_services` не содержит `branch_id`.
4. Изменение цены/длительности `default_service` не меняет `master_service`.
5. Дубликат `(master_id, default_service_id)` → `409`.
6. Клиент видит для услуги только мастеров филиала с настроенной услугой.
7. `master_service` на неактивной `default_service` не видна клиенту, но редактируема мастером с `visible: false` в админке.
8. Реактивация `default_service` возвращает `master_service` в каталог без ручных действий.
9. `master.branch_id` отсутствует; филиалы — только через `master_branch`.
10. `master_branch.active = false` → мастер не виден в этом филиале.
11. Реактивация привязки возвращает мастера в каталог.
12. Ровно одна `master_branch.is_primary = true` на мастера (частичный unique index).
13. Первая привязка → `is_primary = true`.
14. Смена основной атомарно снимает флаг с прежней.
15. `active: false` на основной без `newPrimaryBranchId` (при наличии других активных) → `400`. Без других активных → `400`.
16. Клиентский `GET /masters/{id}/services` не отдаёт скрытые `master_service`.
17. `GET /branches` возвращает только активные филиалы.
18. `GET /branches/{id}/masters` возвращает только активных мастеров с активной привязкой к филиалу.

---

## 8. Отложено

- 🖥️ **Бронирование (следующий этап):**
    - `POST /bookings` (BR-30…BR-32 из прошлой версии ТЗ);
    - `GET /masters/{id}/slots?date=...&masterServiceId=...` — свободные слоты (требует модель расписания мастера);
    - `GET /bookings?clientId=...` — список броней клиента;
    - `PATCH /bookings/{id}` — отмена брони клиентом;
    - модель рабочего расписания мастера (`master_schedule`, `master_time_off`);
    - автоотмена броней при уходе мастера (BR-18…BR-23 из прошлой версии ТЗ);
    - snapshot цены/длительности в брони (BR-5, BR-32).
- 🔔 **Нотификации об автоотмене.** Доменное событие `BookingCancelled(reason = MASTER_LEFT_BRANCH)` — в следующем этапе вместе с бронированием.
- 📊 Отчёты с использованием `is_primary`.
- 🖥️ UI бронирования (оба сценария: через филиал и через мастера).

---

## Приложение A. Клиентские сценарии (для контекста API)

### Сценарий 1: «через филиал»
`GET /branches` → `GET /branches/{id}/services` → `GET /branches/{id}/services/{sid}/masters` → (следующий этап: `POST /bookings`).

### Сценарий 2: «через мастера»
`GET /branches/{id}/masters` → `GET /masters/{id}/branches` → `GET /masters/{id}/services?branchId=...` → (следующий этап: `POST /bookings`).

---

## Приложение B. Типы колонок (сводка)

| Таблица | Колонка | Тип |
|---|---|---|
| `branch` | `active` | `BOOLEAN NOT NULL DEFAULT TRUE` |
| `default_service` | `base_price` | `NUMERIC(10,2) NOT NULL CHECK (> 0)` |
| `default_service` | `base_duration_minutes` | `INTEGER NOT NULL CHECK (> 0)` |
| `default_service` | `active` | `BOOLEAN NOT NULL DEFAULT TRUE` |
| `master_branch` | `is_primary` | `BOOLEAN NOT NULL DEFAULT FALSE` |
| `master_branch` | `active` | `BOOLEAN NOT NULL DEFAULT TRUE` |
| `master_branch` | `valid_from` / `valid_to` | `DATE NULL` |
| `master_branch` | `created_at` / `updated_at` | `TIMESTAMP NOT NULL DEFAULT now()` |
| `master_service` | `price` | `NUMERIC(10,2) NOT NULL CHECK (> 0)` |
| `master_service` | `duration_minutes` | `INTEGER NOT NULL CHECK (> 0)` |

**Enum'ы:** только `@Enumerated(EnumType.STRING)`. `ORDINAL` запрещён.

**Даты/время:** `LocalDate` для `DATE`, `LocalDateTime` для `TIMESTAMP`. `java.sql.Timestamp` не использовать.

---

## Приложение C. Что изменилось относительно версии 1.1

- Убраны все правила и эндпоинты, связанные с бронированием (BR-5, BR-18…BR-23, BR-30…BR-32, `POST /bookings`). Перенесены в раздел «Отложено».
- Добавлены эндпоинты `GET /branches` и `GET /branches/{id}/masters` — нужны фронту, чтобы начать клиентские сценарии.
- Добавлены критерии приёмки #17, #18 под новые эндпоинты.
- `booking` убрана из модели данных текущей итерации.
- Раздел «Отложено» расширен: перечислены все бронировочные эндпоинты и модель расписания, которые понадобятся на следующем этапе.