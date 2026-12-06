package com.architecture.hexagonal.infrastructure.inbound.job.scheduled.inbox.executor.impl;

import com.architecture.hexagonal.domain.port.out.configuration.SchedulerConfigurationPort;
import com.architecture.hexagonal.infrastructure.inbound.job.scheduled.inbox.adapter.impl.InboxSchedulerAdapterImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InboxSchedulerImpl implements SchedulingConfigurer {

  private final SchedulerConfigurationPort schedulerConfigurationPort;
  private final InboxSchedulerAdapterImpl inboxSchedulerAdapterImpl;

  @Override
  public void configureTasks(final ScheduledTaskRegistrar taskRegistrar) {
    taskRegistrar.addFixedDelayTask(
        inboxSchedulerAdapterImpl::scheduleProcess,
        schedulerConfigurationPort.getInboxScheduler().pollingInterval());
  }

  public void scheduleProcess() {
    inboxSchedulerAdapterImpl.scheduleProcess();
  }
}
