package ru.mirea.java.lesson07;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Готовая «история» с пары про коллекции: {@code List} + {@code Map}.
 * Эталон поведения для JDBC-реализации.
 */
public final class InMemoryOrderUseCase implements OrderUseCase {

  private final List<Order> orders = new ArrayList<>();
  private final Map<String, Order> byName = new HashMap<>();

  @Override
  public void add(Order order) {
    orders.add(order);
    byName.put(order.name, order);
  }

  @Override
  public Optional<Order> findByName(String name) {
    return Optional.ofNullable(byName.get(name));
  }

  @Override
  public Set<String> uniqueNames() {
    return new HashSet<>(byName.keySet());
  }

  @Override
  public List<Order> topByDistance(int n) {
    List<Order> copy = new ArrayList<>(orders);
    copy.sort(Comparator.comparingDouble(Order::distance).reversed());
    if (n >= copy.size()) {
      return copy;
    }
    return new ArrayList<>(copy.subList(0, Math.max(0, n)));
  }
}
