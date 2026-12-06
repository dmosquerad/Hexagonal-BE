package com.architecture.hexagonal.infrastructure.outbound.database.postgresql.config;

import java.time.Clock;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PostgresqlClockConfig {

  @NoArgsConstructor(access = AccessLevel.PRIVATE)
  public static final class PostgresqlBeanNaming {

    public static final String POSTGRESQL_CLOCK = "postgresqlClock";
  }

  @Bean(PostgresqlBeanNaming.POSTGRESQL_CLOCK)
  public Clock postgresqlClock() {
    return Clock.systemUTC();
  }
}
