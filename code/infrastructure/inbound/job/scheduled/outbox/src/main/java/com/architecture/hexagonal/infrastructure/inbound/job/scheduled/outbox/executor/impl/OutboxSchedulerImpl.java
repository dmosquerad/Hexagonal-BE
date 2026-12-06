package com.architecture.hexagonal.infrastructure.inbound.job.scheduled.outbox.executor.impl;

import com.architecture.hexagonal.domain.port.out.configuration.SchedulerConfigurationPort;
import com.architecture.hexagonal.infrastructure.inbound.job.scheduled.outbox.adapter.impl.OutboxSchedulerAdapterImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OutboxSchedulerImpl implements SchedulingConfigurer {

  private final SchedulerConfigurationPort schedulerConfigurationPort;
  private final OutboxSchedulerAdapterImpl outboxSchedulerAdapterImpl;

  @Override
  public void configureTasks(final ScheduledTaskRegistrar taskRegistrar) {
    taskRegistrar.addFixedDelayTask(
        outboxSchedulerAdapterImpl::scheduleRetry,
        schedulerConfigurationPort.getOutboxScheduler().pollingInterval());
  }

  public void scheduleRetry() {
    outboxSchedulerAdapterImpl.scheduleRetry();
  }
}
