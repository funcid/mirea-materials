package ru.mirea.java.lesson07b;

import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * JPQL ({@code @Query} без {@code nativeQuery}): фильтрация и сортировка в БД.
 * {@link Pageable} вместо SQL {@code LIMIT}.
 */
public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

  @Query("""
      SELECT e FROM OrderEntity e
      WHERE e.name = :name
      ORDER BY e.id DESC
      """)
  List<OrderEntity> findLatestByName(@Param("name") String name, Pageable pageable);

  @Query("SELECT DISTINCT e.name FROM OrderEntity e")
  List<String> findDistinctNames();

  /** Квадрат расстояния — тот же порядок, что и у SQRT, без native-функций. */
  @Query("""
      SELECT e FROM OrderEntity e
      ORDER BY (e.toX - e.fromX) * (e.toX - e.fromX)
             + (e.toY - e.fromY) * (e.toY - e.fromY) DESC
      """)
  List<OrderEntity> findTopByDistance(Pageable pageable);
}
