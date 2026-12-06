package com.architecture.hexagonal.domain.model.vo.outbox;

import static org.assertj.core.api.Assertions.assertThat;

import com.architecture.hexagonal.domain.databuilder.model.vo.outbox.SchedulerOutboxConfigurationVoTestDataBuilder;
import java.time.Duration;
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

    assertThat(configuration)
        .isEqualTo(new SchedulerOutboxConfigurationVo(pollingInterval, lockAtMostFor, 3));
  }
}
