package com.architecture.hexagonal.infrastructure.outbound.database.postgresql.config;

import java.time.Clock;
import java.util.TimeZone;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.hibernate.cfg.JdbcSettings;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Role;

@Configuration
@Role(BeanDefinition.ROLE_INFRASTRUCTURE)
public class PostgresqlConfig {

  @NoArgsConstructor(access = AccessLevel.PRIVATE)
  public static final class PostgresqlBeanNaming {

    public static final String POSTGRESQL_CLOCK = "postgresqlClock";
  }

  @Bean(PostgresqlBeanNaming.POSTGRESQL_CLOCK)
  public Clock postgresqlClock() {
    return Clock.systemUTC();
  }

  @Bean
  @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
  public HibernatePropertiesCustomizer hibernateTimeZoneCustomizer(
      @Qualifier(PostgresqlBeanNaming.POSTGRESQL_CLOCK) final Clock clock) {
    return hibernateProperties ->
        hibernateProperties.put(JdbcSettings.JDBC_TIME_ZONE, TimeZone.getTimeZone(clock.getZone()));
  }
}
