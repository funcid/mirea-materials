package ru.mirea.java.lesson07;

import java.util.List;
import java.util.Set;

/**
 * Занятие: JDBC через тот же {@link OrderUseCase}.
 *
 * <ol>
 *   <li>{@link InMemoryOrderUseCase} (эталон) = удовл.</li>
 *   <li>{@link JdbcOrderUseCase} совпадает с InMemory = хорошо.</li>
 *   <li>{@link SqlInjectionDemo} + Adminer = отлично.</li>
 * </ol>
 *
 * <p>Следующий модуль {@code 07b-hibernate-repository} — то же без SQL, на Repository.
 *
 * <p>PostgreSQL: {@code docker compose up -d}, Adminer — {@code http://localhost:8080}.
 */
public final class Main {

  public static void main(String[] args) throws Exception {
    List<Order> batch = demoOrders();

    System.out.println("=== InMemory (эталон с пары про коллекции) ===");
    fillAndPrint(new InMemoryOrderUseCase(), batch);

    System.out.println();
    System.out.println("=== JDBC (PostgreSQL) ===");
    try {
      DatabaseSupport.truncateOrders();
      try (JdbcOrderUseCase jdbc = new JdbcOrderUseCase(
          DatabaseUrls.POSTGRES,
          DatabaseUrls.POSTGRES_USER,
          DatabaseUrls.POSTGRES_PASSWORD)) {
        fillAndPrint(jdbc, batch);
      }
    } catch (Exception e) {
      System.out.println("PostgreSQL недоступен: " + e.getMessage());
      System.out.println("Запустите: docker compose up -d  (из каталога 07-jdbc-orm)");
      return;
    }

    System.out.println();
    System.out.println("=== Statement vs PreparedStatement (инъекция) ===");
    SqlInjectionDemo.run();
  }

  private static void fillAndPrint(OrderUseCase useCase, List<Order> batch) {
    for (Order order : batch) {
      useCase.add(order);
    }

    System.out.println("findByName(Суши) = " + useCase.findByName("Суши").orElse(null));
    System.out.println("findByName(Такси) = " + useCase.findByName("Такси").orElse(null));
    System.out.println("findByName(Пицца) = " + useCase.findByName("Пицца").orElse(null));

    Set<String> names = useCase.uniqueNames();
    System.out.println("uniqueNames = " + names);

    List<Order> top = useCase.topByDistance(3);
    System.out.println("topByDistance(3):");
    for (Order order : top) {
      System.out.println("  " + order);
    }
  }

  private static List<Order> demoOrders() {
    return List.of(
        new Order("Пицца", new Position(0, 0), new Position(30, 40)),
        new Order("Суши", new Position(10, 10), new Position(12, 10)),
        new Order("Документы", new Position(0, 0), new Position(100, 0)),
        new Order("Пицца", new Position(5, 5), new Position(8, 9)),
        new Order("Цветы", new Position(0, 0), new Position(60, 80))
    );
  }
}
