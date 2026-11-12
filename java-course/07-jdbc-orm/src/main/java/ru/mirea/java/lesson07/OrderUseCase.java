package ru.mirea.java.lesson07;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Контракт работы с заказами.
 *
 * <p>{@link InMemoryOrderUseCase} → {@link JdbcOrderUseCase}.
 * Без SQL — в модуле {@code 07b-hibernate-repository}.
 */
public interface OrderUseCase {

  void add(Order order);

  Optional<Order> findByName(String name);

  Set<String> uniqueNames();

  List<Order> topByDistance(int n);
}
