package ru.mirea.java.lesson07;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Реализация {@link OrderUseCase} через JDBC (PostgreSQL).
 *
 * <p>Поведение совпадает с {@link InMemoryOrderUseCase}:
 * при дубликате имени {@code findByName} возвращает последний добавленный.
 *
 * <p>CRUD — через {@code PreparedStatement} (см. также {@link SqlInjectionDemo}).
 */
public final class JdbcOrderUseCase implements OrderUseCase, AutoCloseable {

  private final Connection connection;

  public JdbcOrderUseCase(String jdbcUrl, String user, String password) throws SQLException {
    this.connection = DriverManager.getConnection(jdbcUrl, user, password);
    initSchema();
  }

  private void initSchema() throws SQLException {
    String ddl = loadSchemaSql();
    try (Statement statement = connection.createStatement()) {
      statement.execute(ddl);
    }
  }

  private static String loadSchemaSql() {
    try (InputStream in = JdbcOrderUseCase.class.getResourceAsStream("/schema.sql")) {
      if (in == null) {
        throw new IllegalStateException("Не найден classpath:/schema.sql");
      }
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new IllegalStateException("Не удалось прочитать schema.sql", e);
    }
  }

  @Override
  public void add(Order order) {
    String sql = "INSERT INTO orders (name, from_x, from_y, to_x, to_y) VALUES (?, ?, ?, ?, ?)";
    try (PreparedStatement ps = connection.prepareStatement(sql)) {
      ps.setString(1, order.name);
      ps.setDouble(2, order.from.x);
      ps.setDouble(3, order.from.y);
      ps.setDouble(4, order.to.x);
      ps.setDouble(5, order.to.y);
      ps.executeUpdate();
    } catch (SQLException e) {
      throw new IllegalStateException("add failed", e);
    }
  }

  @Override
  public Optional<Order> findByName(String name) {
    String sql = """
        SELECT name, from_x, from_y, to_x, to_y
        FROM orders
        WHERE name = ?
        ORDER BY id DESC
        LIMIT 1
        """;
    try (PreparedStatement ps = connection.prepareStatement(sql)) {
      ps.setString(1, name);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return Optional.of(mapRow(rs));
        }
        return Optional.empty();
      }
    } catch (SQLException e) {
      throw new IllegalStateException("findByName failed", e);
    }
  }

  @Override
  public Set<String> uniqueNames() {
    String sql = "SELECT DISTINCT name FROM orders";
    try (PreparedStatement ps = connection.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      Set<String> names = new HashSet<>();
      while (rs.next()) {
        names.add(rs.getString("name"));
      }
      return names;
    } catch (SQLException e) {
      throw new IllegalStateException("uniqueNames failed", e);
    }
  }

  @Override
  public List<Order> topByDistance(int n) {
    String sql = "SELECT name, from_x, from_y, to_x, to_y FROM orders";
    try (PreparedStatement ps = connection.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      List<Order> orders = new ArrayList<>();
      while (rs.next()) {
        orders.add(mapRow(rs));
      }
      orders.sort(Comparator.comparingDouble(Order::distance).reversed());
      if (n >= orders.size()) {
        return orders;
      }
      return new ArrayList<>(orders.subList(0, Math.max(0, n)));
    } catch (SQLException e) {
      throw new IllegalStateException("topByDistance failed", e);
    }
  }

  /** Утилита: прочитать текущую строку ResultSet в Order. */
  static Order mapRow(ResultSet rs) throws SQLException {
    String name = rs.getString("name");
    Position from = new Position(rs.getDouble("from_x"), rs.getDouble("from_y"));
    Position to = new Position(rs.getDouble("to_x"), rs.getDouble("to_y"));
    return new Order(name, from, to);
  }

  @Override
  public void close() throws SQLException {
    connection.close();
  }
}
