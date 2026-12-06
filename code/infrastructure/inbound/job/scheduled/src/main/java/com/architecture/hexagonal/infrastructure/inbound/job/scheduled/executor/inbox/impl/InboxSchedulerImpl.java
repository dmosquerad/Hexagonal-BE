package com.architecture.hexagonal.infrastructure.inbound.job.scheduled.executor.inbox.impl;

import com.architecture.hexagonal.domain.model.vo.scheduler.SchedulerLockConfigurationVo;
import com.architecture.hexagonal.domain.port.out.configuration.SchedulerConfigurationPort;
import com.architecture.hexagonal.domain.port.out.repository.scheduler.SchedulerLockPort;
import com.architecture.hexagonal.infrastructure.inbound.job.scheduled.adapter.inbox.impl.InboxSchedulerAdapterImpl;
import com.architecture.hexagonal.infrastructure.inbound.job.scheduled.naming.SchedulerLockNames;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InboxSchedulerImpl implements SchedulingConfigurer {

  private final SchedulerConfigurationPort schedulerConfigurationPort;
  private final InboxSchedulerAdapterImpl inboxSchedulerAdapterImpl;
  private final SchedulerLockPort schedulerLockPort;

  @Override
  public void configureTasks(final ScheduledTaskRegistrar taskRegistrar) {
    taskRegistrar.addFixedDelayTask(
        this::scheduleProcess, schedulerConfigurationPort.getInboxScheduler().pollingInterval());
  }

  public void scheduleProcess() {
    schedulerLockPort.executeWithLock(
        SchedulerLockConfigurationVo.builder()
            .schedulerName(SchedulerLockNames.INBOX_SCHEDULER_NAME)
            .lockAtMostFor(schedulerConfigurationPort.getInboxScheduler().lockAtMostFor())
            .task(inboxSchedulerAdapterImpl::scheduleProcess)
            .build());
  }
}
