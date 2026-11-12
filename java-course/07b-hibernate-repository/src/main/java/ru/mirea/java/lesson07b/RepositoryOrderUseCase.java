package ru.mirea.java.lesson07b;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * UseCase только дергает {@link OrderRepository}.
 * Сортировка и выборка — в JPQL + {@link PageRequest}, не в циклах Java.
 */
@Service
public class RepositoryOrderUseCase implements OrderUseCase {

  private final OrderRepository repository;

  public RepositoryOrderUseCase(OrderRepository repository) {
    this.repository = repository;
  }

  @Override
  @Transactional
  public void add(Order order) {
    repository.save(OrderEntity.from(order));
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<Order> findByName(String name) {
    return repository.findLatestByName(name, PageRequest.of(0, 1)).stream()
        .findFirst()
        .map(OrderEntity::toOrder);
  }

  @Override
  @Transactional(readOnly = true)
  public Set<String> uniqueNames() {
    return new HashSet<>(repository.findDistinctNames());
  }

  @Override
  @Transactional(readOnly = true)
  public List<Order> topByDistance(int n) {
    return repository.findTopByDistance(PageRequest.of(0, Math.max(0, n))).stream()
        .map(OrderEntity::toOrder)
        .toList();
  }
}
