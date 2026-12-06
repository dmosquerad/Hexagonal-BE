package com.architecture.hexagonal.domain.model.vo.inbox;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class SchedulerInboxConfigurationVoTest {

  @Test
  void builderShouldPreserveSchedulerConfiguration() {
    final Duration pollingInterval = Duration.ofSeconds(30);
    final Duration lockAtMostFor = Duration.ofMinutes(5);

    final SchedulerInboxConfigurationVo configuration =
        SchedulerInboxConfigurationVo.builder()
            .pollingInterval(pollingInterval)
            .lockAtMostFor(lockAtMostFor)
            .maxRetries(4)
            .build();

    assertThat(configuration)
        .isEqualTo(new SchedulerInboxConfigurationVo(pollingInterval, lockAtMostFor, 4));
  }
}
