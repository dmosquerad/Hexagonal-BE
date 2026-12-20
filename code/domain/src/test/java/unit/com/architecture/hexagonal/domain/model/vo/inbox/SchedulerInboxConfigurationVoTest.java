package com.architecture.hexagonal.domain.model.vo.inbox;

import java.time.Duration;
import org.assertj.core.api.Assertions;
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

    Assertions.assertThat(configuration)
        .isEqualTo(new SchedulerInboxConfigurationVo(pollingInterval, lockAtMostFor, 4));
  }
}
