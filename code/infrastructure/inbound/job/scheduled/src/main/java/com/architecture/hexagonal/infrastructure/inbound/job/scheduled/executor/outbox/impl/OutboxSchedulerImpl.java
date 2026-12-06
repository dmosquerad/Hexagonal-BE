package com.architecture.hexagonal.infrastructure.inbound.job.scheduled.executor.outbox.impl;

import com.architecture.hexagonal.domain.model.vo.scheduler.SchedulerLockConfigurationVo;
import com.architecture.hexagonal.domain.port.out.configuration.SchedulerConfigurationPort;
import com.architecture.hexagonal.domain.port.out.repository.scheduler.SchedulerLockPort;
import com.architecture.hexagonal.infrastructure.inbound.job.scheduled.adapter.outbox.impl.OutboxSchedulerAdapterImpl;
import com.architecture.hexagonal.infrastructure.inbound.job.scheduled.naming.SchedulerLockNames;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OutboxSchedulerImpl implements SchedulingConfigurer {

  private final SchedulerConfigurationPort schedulerConfigurationPort;
  private final OutboxSchedulerAdapterImpl outboxSchedulerAdapterImpl;
  private final SchedulerLockPort schedulerLockPort;

  @Override
  public void configureTasks(final ScheduledTaskRegistrar taskRegistrar) {
    taskRegistrar.addFixedDelayTask(
        this::scheduleRetry, schedulerConfigurationPort.getOutboxScheduler().pollingInterval());
  }

  public void scheduleRetry() {
    schedulerLockPort.executeWithLock(
        SchedulerLockConfigurationVo.builder()
            .schedulerName(SchedulerLockNames.OUTBOX_SCHEDULER_NAME)
            .lockAtMostFor(schedulerConfigurationPort.getOutboxScheduler().lockAtMostFor())
            .task(outboxSchedulerAdapterImpl::scheduleRetry)
            .build());
  }
}
