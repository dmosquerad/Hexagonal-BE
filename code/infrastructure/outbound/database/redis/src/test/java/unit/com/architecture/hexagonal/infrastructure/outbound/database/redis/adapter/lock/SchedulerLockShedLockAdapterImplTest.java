package com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.lock;

import com.architecture.hexagonal.domain.model.vo.scheduler.SchedulerLockConfigurationVo;
import java.time.Duration;
import net.javacrumbs.shedlock.core.LockConfiguration;
import net.javacrumbs.shedlock.core.LockingTaskExecutor;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SchedulerLockShedLockAdapterImplTest {

  @Mock private LockingTaskExecutor lockingTaskExecutor;
  private SchedulerLockShedLockAdapterImpl schedulerLockShedLockAdapterImpl;

  @BeforeEach
  void setUp() {
    schedulerLockShedLockAdapterImpl = new SchedulerLockShedLockAdapterImpl(lockingTaskExecutor);
  }

  @Test
  void executeWithLockShouldCreateRedisLockConfigurationForGivenScheduler() {
    final Runnable task = Mockito.mock(Runnable.class);
    final SchedulerLockConfigurationVo lockConfiguration =
        SchedulerLockConfigurationVo.builder()
            .schedulerName("inboxScheduler")
            .lockAtMostFor(Duration.ofMinutes(10))
            .task(task)
            .build();

    schedulerLockShedLockAdapterImpl.executeWithLock(lockConfiguration);

    final ArgumentCaptor<LockConfiguration> lockConfigurationCaptor =
        ArgumentCaptor.forClass(LockConfiguration.class);
    Mockito.verify(lockingTaskExecutor)
        .executeWithLock(Mockito.eq(task), lockConfigurationCaptor.capture());
    final LockConfiguration actualLockConfiguration = lockConfigurationCaptor.getValue();
    final LockConfiguration expectedLockConfiguration =
        new LockConfiguration(
            actualLockConfiguration.getLockAtLeastUntil(),
            lockConfiguration.schedulerName(),
            lockConfiguration.lockAtMostFor(),
            Duration.ZERO);
    Assertions.assertThat(actualLockConfiguration)
        .usingRecursiveComparison()
        .isEqualTo(expectedLockConfiguration);
  }

  @Test
  void executeWithOutboxLockShouldUseSeparateRedisLockName() {
    final Runnable task = Mockito.mock(Runnable.class);
    final SchedulerLockConfigurationVo lockConfiguration =
        SchedulerLockConfigurationVo.builder()
            .schedulerName("outboxScheduler")
            .lockAtMostFor(Duration.ofMinutes(20))
            .task(task)
            .build();

    schedulerLockShedLockAdapterImpl.executeWithLock(lockConfiguration);

    final ArgumentCaptor<LockConfiguration> lockConfigurationCaptor =
        ArgumentCaptor.forClass(LockConfiguration.class);
    Mockito.verify(lockingTaskExecutor)
        .executeWithLock(Mockito.eq(task), lockConfigurationCaptor.capture());
    final LockConfiguration actualLockConfiguration = lockConfigurationCaptor.getValue();
    final LockConfiguration expectedLockConfiguration =
        new LockConfiguration(
            actualLockConfiguration.getLockAtLeastUntil(),
            lockConfiguration.schedulerName(),
            lockConfiguration.lockAtMostFor(),
            Duration.ZERO);
    Assertions.assertThat(actualLockConfiguration)
        .usingRecursiveComparison()
        .isEqualTo(expectedLockConfiguration);
  }
}
