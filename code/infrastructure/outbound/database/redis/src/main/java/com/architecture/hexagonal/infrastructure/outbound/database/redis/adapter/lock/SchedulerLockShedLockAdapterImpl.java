package com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.lock;

import com.architecture.hexagonal.domain.model.vo.scheduler.SchedulerLockConfigurationVo;
import com.architecture.hexagonal.domain.port.out.repository.scheduler.SchedulerLockPort;
import java.time.Duration;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import net.javacrumbs.shedlock.core.LockConfiguration;
import net.javacrumbs.shedlock.core.LockingTaskExecutor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SchedulerLockShedLockAdapterImpl implements SchedulerLockPort {

  private static final Duration LOCK_AT_LEAST_FOR = Duration.ZERO;

  private final LockingTaskExecutor lockingTaskExecutor;

  @Override
  public void executeWithLock(final SchedulerLockConfigurationVo lockConfiguration) {
    lockingTaskExecutor.executeWithLock(
        lockConfiguration.task(),
        new LockConfiguration(
            Instant.now(),
            lockConfiguration.schedulerName(),
            lockConfiguration.lockAtMostFor(),
            LOCK_AT_LEAST_FOR));
  }
}
