package com.architecture.hexagonal.domain.model.vo.scheduler;

import java.time.Duration;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class SchedulerLockConfigurationVoTest {

  @Test
  void builderShouldPreserveLockConfiguration() {
    final String schedulerName = "outboxScheduler";
    final Duration lockAtMostFor = Duration.ofMinutes(10);
    final Runnable task = () -> {};

    final SchedulerLockConfigurationVo configuration =
        SchedulerLockConfigurationVo.builder()
            .schedulerName(schedulerName)
            .lockAtMostFor(lockAtMostFor)
            .task(task)
            .build();

    Assertions.assertThat(configuration)
        .isEqualTo(new SchedulerLockConfigurationVo(schedulerName, lockAtMostFor, task));
  }
}
