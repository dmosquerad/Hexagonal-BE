package com.architecture.hexagonal.infrastructure.outbound.database.postgresql.config;

import java.time.Clock;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;
import org.assertj.core.api.Assertions;
import org.hibernate.cfg.JdbcSettings;
import org.junit.jupiter.api.Test;

class PostgresqlConfigTest {

  @Test
  void postgresqlClockShouldUseUtc() {
    final Clock clock = new PostgresqlConfig().postgresqlClock();

    Assertions.assertThat(clock.getZone()).isEqualTo(ZoneOffset.UTC);
  }

  @Test
  void hibernateTimeZoneCustomizerShouldUseClockZone() {
    final ZoneId zoneId = ZoneId.of("Europe/Madrid");
    final Clock clock = Clock.system(zoneId);
    final Map<String, Object> hibernateProperties = new HashMap<>();

    new PostgresqlConfig().hibernateTimeZoneCustomizer(clock).customize(hibernateProperties);

    Assertions.assertThat(hibernateProperties)
        .containsEntry(JdbcSettings.JDBC_TIME_ZONE, TimeZone.getTimeZone(zoneId));
  }
}
