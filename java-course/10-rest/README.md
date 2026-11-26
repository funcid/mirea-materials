# Практика — Spring Boot + REST + PostgreSQL (`10-rest`)

## Цель

Сделать HTTP API на Spring Boot, которое **хранит заказы в PostgreSQL**, а не в памяти.

Продолжение сюжета с модулей `07-jdbc-orm` / `07b-hibernate-repository`: та же таблица `orders`, те же поля. Отличие — доступ к данным через **REST-ручки**, а не через `CommandLineRunner`.

---

## Что нужно сдать

Работающее приложение в модуле `10-rest`:

1. Поднимается командой `./gradlew :10-rest:bootRun`.
2. Ходит в Postgres (тот же, что на JDBC-паре).
3. Реализует все ручки из раздела «Контракт API».
4. В HTTP отдаёт только DTO (`OrderResponse`), не JPA-entity.
5. Поиск и «топ» считают/фильтруют **в БД** (JPQL / Spring Data), а не через `findAll()` + сортировку/фильтр в Java.

---

## Окружение

| Что | Значение |
| --- | --- |
| Java | 21 |
| Модуль | `java-course/10-rest` |
| Postgres | `localhost:5432`, БД `orders`, пользователь/пароль `student` / `student` |
| Приложение | `http://localhost:8081` |
| Adminer | `http://localhost:8080` (контейнер из `07-jdbc-orm`) |

### Поднять БД

```bash
cd java-course/07-jdbc-orm
docker compose up -d
```

Adminer: сервер `postgres`, пользователь `student`, пароль `student`, база `orders`.

### Запустить API

```bash
cd java-course
./gradlew :10-rest:bootRun
```

Приложение слушает **порт 8081**, чтобы не конфликтовать с Adminer на 8080.

---

## Архитектура (обязательные слои)

```
HTTP JSON  →  OrderController  →  OrderRepository  →  PostgreSQL
                 ↕ DTO              ↕ OrderEntity
```

| Класс | Роль |
| --- | --- |
| `Main` | `@SpringBootApplication` |
| `OrderEntity` | JPA-сущность ↔ таблица `orders` |
| `OrderRepository` | `JpaRepository` + свои методы поиска/топа |
| `OrderRequest` | тело `POST /orders` |
| `OrderResponse` | JSON-ответ |
| `OrderController` | маппинг HTTP → вызовы repository, без SQL |

Контроллер не пишет SQL и не работает с `EntityManager` напрямую. SQL/JPQL — только в `OrderRepository`.

---

## Модель данных

Таблица `orders` (уже есть после `docker compose` из `07-jdbc-orm`):

| Колонка | Тип | Поле в Entity |
| --- | --- | --- |
| `id` | `BIGINT`, identity | `id` |
| `name` | `VARCHAR` | `name` |
| `from_x` | `DOUBLE` | `fromX` |
| `from_y` | `DOUBLE` | `fromY` |
| `to_x` | `DOUBLE` | `toX` |
| `to_y` | `DOUBLE` | `toY` |

Квадрат расстояния (для топа, без `SQRT`):

```text
(toX - fromX)² + (toY - fromY)²
```

Тот же порядок, что и у обычного расстояния.

---

## Контракт API

Базовый URL: `http://localhost:8081`

### 1. Список всех заказов

`GET /orders`

- Ответ: `200`, JSON-массив `OrderResponse`.
- Пустая БД → `[]`.

```bash
curl http://localhost:8081/orders
```

### 2. Заказ по id

`GET /orders/{id}`

- Есть → `200` и один объект.
- Нет → **`404`** (тело можно не заморачиваться).

```bash
curl http://localhost:8081/orders/1
curl -i http://localhost:8081/orders/99999
```

### 3. Создать заказ

`POST /orders`  
`Content-Type: application/json`

Тело **без** `id` — id выдаёт БД:

```json
{
  "name": "Пицца",
  "fromX": 0,
  "fromY": 0,
  "toX": 30,
  "toY": 40
}
```

- Ответ: **`201`**, тот же объект с заполненным `id`.
- После POST запись видна в Adminer и в `GET /orders`.

```bash
curl -X POST http://localhost:8081/orders \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"Пицца\",\"fromX\":0,\"fromY\":0,\"toX\":30,\"toY\":40}"
```

### 4. Поиск по имени

`GET /orders/search?name={name}`

- Все заказы, у которых `name` **точно** равен параметру (не substring).
- Несколько строк с одним именем — вернуть все.
- Никого нет → `200` и `[]`.

```bash
curl "http://localhost:8081/orders/search?name=%D0%9F%D0%B8%D1%86%D1%86%D0%B0"
```

(`%D0%9F%D0%B8%D1%86%D1%86%D0%B0` = `Пицца`; в браузере/Postman можно писать кириллицу как есть.)

### 5. Топ по дальности

`GET /orders/top?limit={n}`

- Параметр `limit` обязателен (целое ≥ 1).
- Сортировка: по **убыванию** квадрата расстояния.
- Вернуть не больше `limit` записей.
- Считать порядок в **JPQL** + `Pageable` / `PageRequest`, не в Java после `findAll()`.

```bash
curl "http://localhost:8081/orders/top?limit=3"
```

### Формат `OrderResponse`

```json
{
  "id": 1,
  "name": "Пицца",
  "fromX": 0.0,
  "fromY": 0.0,
  "toX": 30.0,
  "toY": 40.0
}
```

---

## Подсказки по реализации

### `OrderRepository`

Базовые `findAll()`, `findById()`, `save()` уже есть у `JpaRepository`.

Добавьте сами:

- выборку по `name` (derived-метод или `@Query`);
- топ по квадрату расстояния — `@Query` **без** `nativeQuery = true` (JPQL по полям entity) и `Pageable` вместо SQL `LIMIT`.

Пример идеи JPQL для топа (как в `07b`):

```java
@Query("""
    SELECT e FROM OrderEntity e
    ORDER BY (e.toX - e.fromX) * (e.toX - e.fromX)
           + (e.toY - e.fromY) * (e.toY - e.fromY) DESC
    """)
List<OrderEntity> findTopByDistance(Pageable pageable);
```

Вызов: `findTopByDistance(PageRequest.of(0, limit))`.

### `OrderController`

- `@RestController`, инъекция `OrderRepository` через конструктор.
- `@GetMapping` / `@PostMapping`, `@PathVariable`, `@RequestParam`, `@RequestBody`.
- Для `POST` — `@ResponseStatus(HttpStatus.CREATED)` или `ResponseEntity.status(201)`.
- Для отсутствующего id — `ResponseStatusException(HttpStatus.NOT_FOUND)` или `ResponseEntity.notFound()`.

### `application.properties` (ожидаемое)

```properties
server.port=8081
spring.datasource.url=jdbc:postgresql://localhost:5432/orders
spring.datasource.username=student
spring.datasource.password=student
spring.jpa.hibernate.ddl-auto=update
spring.jpa.open-in-view=false
```

---

## Чеклист приёмки

Пройдите по порядку; всё должно выполняться на свежем `bootRun`:

- [ ] Postgres и Adminer подняты, в Adminer видна таблица `orders`
- [ ] `GET /orders` отвечает `200` и JSON-массивом
- [ ] `POST /orders` отвечает `201`, в теле есть `id`, в Adminer появилась строка
- [ ] Повторный `GET /orders` содержит созданный заказ
- [ ] `GET /orders/{id}` для существующего id → `200`
- [ ] `GET /orders/{id}` для несуществующего → `404`
- [ ] `GET /orders/search?name=...` возвращает только заказы с этим именем
- [ ] `GET /orders/top?limit=3` возвращает не больше 3 заказов, от дальних к ближним
- [ ] В коде топа/поиска нет `findAll()` + `sort` / `stream` «вместо» запроса к БД
- [ ] В JSON нет лишних полей Hibernate; наружу только `OrderResponse`

---

## Не требуется

- Spring Security, авторизация
- Thymeleaf / UI
- Автотесты
- Отдельный UseCase / Service-слой (контроллер → repository достаточно)
- Native SQL (`nativeQuery = true`)
- Свой `docker-compose` — используйте из `07-jdbc-orm`
- Удаление и обновление заказов (`PUT`/`DELETE`)

---

## Зависимости модуля

В `build.gradle.kts` модуля:

- `spring-boot-starter-web`
- `spring-boot-starter-data-jpa`
- runtime: `org.postgresql:postgresql`
- Spring Boot **3.3.x** (как в `07b-hibernate-repository`)
