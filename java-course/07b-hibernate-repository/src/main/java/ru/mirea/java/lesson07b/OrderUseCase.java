package ru.mirea.java.lesson07b;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Тот же контракт, что в {@code 07-jdbc-orm}. */
public interface OrderUseCase {

  void add(Order order);

  Optional<Order> findByName(String name);

  Set<String> uniqueNames();

  List<Order> topByDistance(int n);
}
