package com.architecture.hexagonal.infrastructure.inbound.job.scheduled.outbox.executor.impl;

import com.architecture.hexagonal.domain.port.out.configuration.SchedulerConfigurationPort;
import com.architecture.hexagonal.infrastructure.inbound.job.scheduled.outbox.adapter.OutboxSchedulerAdapter;
import com.architecture.hexagonal.infrastructure.inbound.job.scheduled.outbox.executor.OutboxScheduler;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OutboxSchedulerImpl implements OutboxScheduler, SchedulingConfigurer {

  private final SchedulerConfigurationPort schedulerConfigurationPort;
  private final OutboxSchedulerAdapter outboxSchedulerAdapter;

  @Override
  public void configureTasks(final ScheduledTaskRegistrar taskRegistrar) {
    taskRegistrar.addFixedDelayTask(
        outboxSchedulerAdapter::scheduleRetry,
        schedulerConfigurationPort.getOutboxScheduler().pollingInterval());
  }

  public void scheduleRetry() {
    outboxSchedulerAdapter.scheduleRetry();
  }
}
