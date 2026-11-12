# Пара — Hibernate + JPQL Repository (`07b-hibernate-repository`)

После JDBC (`07`): тот же `OrderUseCase`, запросы в `@Query` **без** `nativeQuery = true` (JPQL).  
Считать в БД, не `findAll()` → сортировка в Java.

## Цель

| Плохо | Хорошо |
| --- | --- |
| `findAll()` + `sort` / `HashSet` в Java | `DISTINCT`, `ORDER BY` в JPQL + `PageRequest` |
| Native SQL, привязанный к PostgreSQL | JPQL по полям Entity (`e.fromX`, …) |

## JPQL в `OrderRepository`

```java
SELECT e FROM OrderEntity e WHERE e.name = :name ORDER BY e.id DESC
// лимит: PageRequest.of(0, 1)

SELECT DISTINCT e.name FROM OrderEntity e

SELECT e FROM OrderEntity e
ORDER BY (e.toX - e.fromX) * (e.toX - e.fromX)
       + (e.toY - e.fromY) * (e.toY - e.fromY) DESC
// лимит: PageRequest.of(0, n)
```

Квадрат расстояния даёт тот же порядок, что и `SQRT`, и остаётся чистым JPQL.

## Запуск

```bash
cd 07-jdbc-orm && docker compose up -d
./gradlew :07b-hibernate-repository:bootRun
```

## Что рассказать

1. JPQL оперирует Entity и полями Java, Hibernate переводит в SQL.
2. В стандартном JPQL нет `LIMIT` — используем `Pageable` / `PageRequest`.
3. Repository — место для запросов; UseCase только вызывает методы.
