package ru.mirea.java.lesson07;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

/** Вспомогательные операции для демо (не часть задания). */
public final class DatabaseSupport {

  private DatabaseSupport() {}

  /** Очистить таблицу перед очередным UseCase, чтобы вывод совпадал с InMemory. */
  public static void truncateOrders() throws Exception {
    try (Connection connection = DriverManager.getConnection(
            DatabaseUrls.POSTGRES,
            DatabaseUrls.POSTGRES_USER,
            DatabaseUrls.POSTGRES_PASSWORD);
        Statement statement = connection.createStatement()) {
      statement.execute("TRUNCATE orders RESTART IDENTITY");
    }
  }
}
