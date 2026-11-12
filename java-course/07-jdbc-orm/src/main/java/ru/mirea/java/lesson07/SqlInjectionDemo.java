package ru.mirea.java.lesson07;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Демо для доски: почему склейка SQL в {@link Statement} опасна,
 * а {@link PreparedStatement} — нет.
 *
 * <p>«Ввод пользователя» ниже имитирует строку из формы / API.
 */
public final class SqlInjectionDemo {

  /** Классическая инъекция: условие всегда истинно → вернутся все строки. */
  private static final String MALICIOUS_INPUT = "Суши' OR '1'='1";

  private SqlInjectionDemo() {}

  public static void run() throws Exception {
    try (Connection connection = DriverManager.getConnection(
        DatabaseUrls.POSTGRES,
        DatabaseUrls.POSTGRES_USER,
        DatabaseUrls.POSTGRES_PASSWORD)) {

      seedIfEmpty(connection);

      System.out.println("«Ввод пользователя»: " + MALICIOUS_INPUT);
      System.out.println();

      System.out.println("--- Statement (склейка строк) — уязвимо ---");
      System.out.println("SQL фактически:");
      System.out.println("  SELECT name FROM orders WHERE name = '" + MALICIOUS_INPUT + "'");
      findByNameUnsafe(connection, MALICIOUS_INPUT);

      System.out.println();
      System.out.println("--- PreparedStatement (?, setString) — безопасно ---");
      System.out.println("SQL шаблон: SELECT name FROM orders WHERE name = ?");
      System.out.println("параметр 1 = " + MALICIOUS_INPUT + "  (данные, не код)");
      findByNameSafe(connection, MALICIOUS_INPUT);
    }
  }

  /** Плохо: значение вклеивается в SQL → можно сломать запрос. */
  private static void findByNameUnsafe(Connection connection, String name) throws Exception {
    String sql = "SELECT name FROM orders WHERE name = '" + name + "'";
    try (Statement statement = connection.createStatement();
        ResultSet rs = statement.executeQuery(sql)) {
      printNames(rs);
    }
  }

  /** Хорошо: плейсхолдер ?, драйвер экранирует значение. */
  private static void findByNameSafe(Connection connection, String name) throws Exception {
    String sql = "SELECT name FROM orders WHERE name = ?";
    try (PreparedStatement ps = connection.prepareStatement(sql)) {
      ps.setString(1, name);
      try (ResultSet rs = ps.executeQuery()) {
        printNames(rs);
      }
    }
  }

  private static void printNames(ResultSet rs) throws Exception {
    int count = 0;
    while (rs.next()) {
      count++;
      System.out.println("  → " + rs.getString("name"));
    }
    if (count == 0) {
      System.out.println("  → (пусто)");
    } else {
      System.out.println("  строк: " + count);
    }
  }

  private static void seedIfEmpty(Connection connection) throws Exception {
    try (Statement count = connection.createStatement();
        ResultSet rs = count.executeQuery("SELECT COUNT(*) FROM orders")) {
      rs.next();
      if (rs.getInt(1) > 0) {
        return;
      }
    }
    try (PreparedStatement ps = connection.prepareStatement(
        "INSERT INTO orders (name, from_x, from_y, to_x, to_y) VALUES (?, ?, ?, ?, ?)")) {
      insert(ps, "Суши", 10, 10, 12, 10);
      insert(ps, "Пицца", 0, 0, 30, 40);
      insert(ps, "Цветы", 0, 0, 60, 80);
    }
  }

  private static void insert(
      PreparedStatement ps, String name, double fx, double fy, double tx, double ty)
      throws Exception {
    ps.setString(1, name);
    ps.setDouble(2, fx);
    ps.setDouble(3, fy);
    ps.setDouble(4, tx);
    ps.setDouble(5, ty);
    ps.executeUpdate();
  }
}
