package com.architecture.hexagonal.domain.model.vo.outbox;

import com.architecture.hexagonal.domain.databuilder.model.vo.outbox.SchedulerOutboxConfigurationVoTestDataBuilder;
import java.time.Duration;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class SchedulerOutboxConfigurationVoTest {

  @Test
  void builderShouldPreserveSchedulerConfiguration() {
    final Duration pollingInterval = Duration.ofSeconds(20);
    final Duration lockAtMostFor = Duration.ofMinutes(8);

    final SchedulerOutboxConfigurationVo configuration =
        SchedulerOutboxConfigurationVoTestDataBuilder.builder()
            .pollingInterval(pollingInterval)
            .lockAtMostFor(lockAtMostFor)
            .maxRetries(3)
            .build()
            .schedulerOutboxConfigurationVo();

    Assertions.assertThat(configuration)
        .isEqualTo(new SchedulerOutboxConfigurationVo(pollingInterval, lockAtMostFor, 3));
  }
}
