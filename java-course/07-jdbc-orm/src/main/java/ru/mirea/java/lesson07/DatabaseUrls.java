package ru.mirea.java.lesson07;

/** JDBC URL и учётки для пары (PostgreSQL из docker-compose). */
public final class DatabaseUrls {

  public static final String POSTGRES = "jdbc:postgresql://localhost:5432/orders";
  public static final String POSTGRES_USER = "student";
  public static final String POSTGRES_PASSWORD = "student";

  private DatabaseUrls() {}
}
