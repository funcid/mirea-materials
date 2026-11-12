package ru.mirea.java.lesson07b;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "orders")
public class OrderEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String name;

  @Column(name = "from_x", nullable = false)
  private double fromX;

  @Column(name = "from_y", nullable = false)
  private double fromY;

  @Column(name = "to_x", nullable = false)
  private double toX;

  @Column(name = "to_y", nullable = false)
  private double toY;

  protected OrderEntity() {
  }

  public OrderEntity(String name, double fromX, double fromY, double toX, double toY) {
    this.name = name;
    this.fromX = fromX;
    this.fromY = fromY;
    this.toX = toX;
    this.toY = toY;
  }

  static OrderEntity from(Order order) {
    return new OrderEntity(
        order.name,
        order.from.x,
        order.from.y,
        order.to.x,
        order.to.y
    );
  }

  Order toOrder() {
    return new Order(name, new Position(fromX, fromY), new Position(toX, toY));
  }

  public Long getId() {
    return id;
  }

  public String getName() {
    return name;
  }
}
