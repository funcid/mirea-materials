package ru.mirea.java.lesson07b;

import java.util.List;
import java.util.Set;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * Repository + JPQL: DISTINCT / ORDER BY в запросе, лимит через {@code PageRequest}.
 *
 * <p>Postgres из {@code 07-jdbc-orm}: {@code docker compose up -d}.
 */
@SpringBootApplication
public class Main {

  public static void main(String[] args) {
    SpringApplication.run(Main.class, args);
  }

  @Bean
  CommandLineRunner demo(OrderRepository repository, RepositoryOrderUseCase useCase) {
    return args -> {
      List<Order> batch = demoOrders();

      System.out.println("=== InMemory (эталон, логика в Java) ===");
      fillAndPrint(new InMemoryOrderUseCase(), batch);

      System.out.println();
      System.out.println("=== Repository + JPQL (без nativeQuery) ===");
      repository.deleteAll();
      fillAndPrint(useCase, batch);

      System.out.println();
      System.out.println("Смотрите @Query в OrderRepository — JPQL по полям Entity, LIMIT через PageRequest");
    };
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
