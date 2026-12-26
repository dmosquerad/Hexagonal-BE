package com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.adapter.lock;

import com.architecture.hexagonal.domain.model.vo.scheduler.SchedulerLockConfigurationVo;
import com.architecture.hexagonal.domain.port.out.repository.scheduler.SchedulerLockPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.lock.SchedulerLockShedLockAdapterImpl;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisIT;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisTestApplication;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.assertj.core.api.Assertions;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(
    classes = {RedisTestApplication.class, SchedulerLockShedLockAdapterImpl.class})
class SchedulerLockShedLockAdapterImplTestIT extends RedisIT {

  @Autowired private SchedulerLockPort schedulerLockPort;

  @Test
  void executeWithLockShouldRunTaskWhenLockIsAvailable() {
    final AtomicInteger executionCount = new AtomicInteger();
    final SchedulerLockConfigurationVo lockConfiguration =
        SchedulerLockConfigurationVo.builder()
            .schedulerName("redis-lock-integration-test")
            .lockAtMostFor(Duration.ofMinutes(1))
            .task(executionCount::incrementAndGet)
            .build();

    schedulerLockPort.executeWithLock(lockConfiguration);

    Assertions.assertThat(executionCount).hasValue(1);
  }

  @Test
  void executeWithLockShouldNotRunAnotherTaskWhileLockIsHeld() throws Exception {
    final CountDownLatch started = new CountDownLatch(1);
    final CountDownLatch release = new CountDownLatch(1);
    final AtomicInteger executionCount = new AtomicInteger();
    final SchedulerLockConfigurationVo lockConfiguration =
        SchedulerLockConfigurationVo.builder()
            .schedulerName("redis-lock-concurrent-integration-test")
            .lockAtMostFor(Duration.ofMinutes(1))
            .task(
                () -> {
                  executionCount.incrementAndGet();
                  started.countDown();
                  try {
                    if (!release.await(10, TimeUnit.SECONDS)) {
                      throw new IllegalStateException();
                    }
                  } catch (final InterruptedException failure) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException();
                  }
                })
            .build();

    try (final ExecutorService executor = Executors.newSingleThreadExecutor()) {
      final Future<?> first =
          executor.submit(() -> schedulerLockPort.executeWithLock(lockConfiguration));
      try {
        Awaitility.await().atMost(Duration.ofSeconds(5)).until(() -> started.getCount() == 0);
        schedulerLockPort.executeWithLock(lockConfiguration);
        Assertions.assertThat(executionCount).hasValue(1);
      } finally {
        release.countDown();
      }
      first.get(5, TimeUnit.SECONDS);
    }
  }
}
