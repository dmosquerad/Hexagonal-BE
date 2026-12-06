package com.architecture.hexagonal.domain.model.vo.scheduler;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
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

    assertThat(configuration)
        .isEqualTo(new SchedulerLockConfigurationVo(schedulerName, lockAtMostFor, task));
  }
}
