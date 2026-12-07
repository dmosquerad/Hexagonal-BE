package com.architecture.hexagonal.infrastructure.outbound.database.postgresql.config;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterAll;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class PostgresqlIT {

  private static Path redissonConfiguration;

  @Container
  @ServiceConnection
  static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

  @Container
  static GenericContainer<?> redis =
      new GenericContainer<>(DockerImageName.parse("redis:8-alpine")).withExposedPorts(6379);

  @DynamicPropertySource
  static void configure(final DynamicPropertyRegistry registry) {
    redissonConfiguration = createRedissonTestConfiguration();
    registry.add(
        "spring.jpa.properties.hibernate.cache.redisson.config",
        redissonConfiguration::toString);
    registry.add("spring.jpa.hibernate.ddl-auto", () -> "create");
    registry.add("spring.jpa.show-sql", () -> "true");
    registry.add("spring.jpa.properties.hibernate.format_sql", () -> "true");
    registry.add("spring.jpa.properties.hibernate.use_sql_comments", () -> "true");
    registry.add("spring.jpa.properties.hibernate.generate_statistics", () -> "true");
  }

  private static Path createRedissonTestConfiguration() {
    try {
      final Path config = Files.createTempFile("postgresql-it-redisson-", ".yml");
      Files.writeString(
          config,
          """
              singleServerConfig:
                address: "redis://%s:%s"
              """
              .formatted(redis.getHost(), redis.getMappedPort(6379)));
      return config;
    } catch (final IOException exception) {
      throw new UncheckedIOException("Unable to create Redisson test configuration", exception);
    }
  }

}
