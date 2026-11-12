# Пара — JDBC (`07-jdbc-orm`)

Тот же контракт `OrderUseCase`, хранилище — PostgreSQL через ручной JDBC.

Следующий шаг без SQL: модуль [`07b-hibernate-repository`](../07b-hibernate-repository/).

## Цель

`InMemoryOrderUseCase` → `JdbcOrderUseCase`.  
Почему `Statement` со склейкой опасен, а `PreparedStatement` — нет (`SqlInjectionDemo`).

## Хронометраж (~90 мин)

| Блок | Время | Содержание |
| --- | --- | --- |
| Мост от коллекций | 10 мин | InMemory: эталон. Зачем интерфейс `OrderUseCase` |
| JDBC | 25 мин | `Connection`, `PreparedStatement`, `ResultSet`; разбор `JdbcOrderUseCase` |
| Statement vs Prepared | 15 мин | `SqlInjectionDemo` + Adminer |
| Практика / сверка | 30 мин | Вывод JDBC = InMemory; строки в Adminer |
| Мост к 07b | 10 мин | «А можно без SQL?» → Repository |

## Запуск

```bash
cd 07-jdbc-orm
docker compose up -d

# из java-course/
./gradlew :07-jdbc-orm:run
```

### Adminer

http://localhost:8080 · сервер `postgres` · `student` / `student` / `orders`

### JDBC URL

`jdbc:postgresql://localhost:5432/orders`
