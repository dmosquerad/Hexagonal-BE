package com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.adapter.lock;

import static org.assertj.core.api.Assertions.assertThat;

import com.architecture.hexagonal.domain.model.vo.scheduler.SchedulerLockConfigurationVo;
import com.architecture.hexagonal.domain.port.out.repository.scheduler.SchedulerLockPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.lock.SchedulerLockShedLockAdapterImpl;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisTestApplication;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisIT;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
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

    assertThat(executionCount).hasValue(1);
  }
}
