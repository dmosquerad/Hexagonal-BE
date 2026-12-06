package com.architecture.hexagonal.infrastructure.inbound.job.scheduled.executor.inbox.impl;

import com.architecture.hexagonal.domain.databuilder.model.vo.inbox.SchedulerInboxConfigurationVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.inbox.SchedulerInboxConfigurationVo;
import com.architecture.hexagonal.domain.model.vo.scheduler.SchedulerLockConfigurationVo;
import com.architecture.hexagonal.domain.port.out.configuration.SchedulerConfigurationPort;
import com.architecture.hexagonal.domain.port.out.repository.scheduler.SchedulerLockPort;
import com.architecture.hexagonal.infrastructure.inbound.job.scheduled.adapter.inbox.impl.InboxSchedulerAdapterImpl;
import com.architecture.hexagonal.infrastructure.inbound.job.scheduled.naming.SchedulerLockNames;
import java.time.Duration;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;

@ExtendWith(MockitoExtension.class)
class InboxSchedulerImplTest {

  @Mock private InboxSchedulerAdapterImpl inboxSchedulerAdapterImpl;
  @Mock private SchedulerConfigurationPort schedulerConfigurationPort;
  @Mock private ScheduledTaskRegistrar scheduledTaskRegistrar;
  @Mock private SchedulerLockPort schedulerLockPort;
  private InboxSchedulerImpl inboxSchedulerImpl;

  @BeforeEach
  void setUp() {
    inboxSchedulerImpl =
        new InboxSchedulerImpl(
            schedulerConfigurationPort, inboxSchedulerAdapterImpl, schedulerLockPort);
  }

  @Test
  void configureTasksShouldRegisterProcessWithConfiguredInterval() {
    final SchedulerInboxConfigurationVo schedulerConfig =
        SchedulerInboxConfigurationVoTestDataBuilder.builder()
            .pollingInterval(Duration.ofSeconds(30))
            .lockAtMostFor(Duration.ofMinutes(7))
            .build()
            .schedulerInboxConfigurationVo();
    Mockito.when(schedulerConfigurationPort.getInboxScheduler()).thenReturn(schedulerConfig);

    inboxSchedulerImpl.configureTasks(scheduledTaskRegistrar);

    final ArgumentCaptor<Runnable> processCaptor = ArgumentCaptor.forClass(Runnable.class);
    final ArgumentCaptor<Duration> intervalCaptor = ArgumentCaptor.forClass(Duration.class);
    Mockito.verify(scheduledTaskRegistrar)
        .addFixedDelayTask(processCaptor.capture(), intervalCaptor.capture());
    Assertions.assertThat(intervalCaptor.getValue()).isEqualTo(Duration.ofSeconds(30));
    Mockito.verify(schedulerConfigurationPort).getInboxScheduler();

    processCaptor.getValue().run();
    Mockito.verify(schedulerConfigurationPort, Mockito.times(2)).getInboxScheduler();
    final ArgumentCaptor<SchedulerLockConfigurationVo> lockConfigurationCaptor =
        ArgumentCaptor.forClass(SchedulerLockConfigurationVo.class);
    Mockito.verify(schedulerLockPort).executeWithLock(lockConfigurationCaptor.capture());
    Assertions.assertThat(lockConfigurationCaptor.getValue())
        .isEqualTo(
            SchedulerLockConfigurationVo.builder()
                .schedulerName(SchedulerLockNames.INBOX_SCHEDULER_NAME)
                .lockAtMostFor(Duration.ofMinutes(7))
                .task(lockConfigurationCaptor.getValue().task())
                .build());
    lockConfigurationCaptor.getValue().task().run();
    Mockito.verify(inboxSchedulerAdapterImpl).scheduleProcess();
  }

  @Test
  void scheduleProcessShouldDispatchInboxRetryCommand() {
    Mockito.when(schedulerConfigurationPort.getInboxScheduler())
        .thenReturn(
            SchedulerInboxConfigurationVoTestDataBuilder.builder()
                .build()
                .schedulerInboxConfigurationVo());
    inboxSchedulerImpl.scheduleProcess();

    final ArgumentCaptor<SchedulerLockConfigurationVo> lockConfigurationCaptor =
        ArgumentCaptor.forClass(SchedulerLockConfigurationVo.class);
    Mockito.verify(schedulerLockPort).executeWithLock(lockConfigurationCaptor.capture());
    Assertions.assertThat(lockConfigurationCaptor.getValue())
        .isEqualTo(
            SchedulerLockConfigurationVo.builder()
                .schedulerName(SchedulerLockNames.INBOX_SCHEDULER_NAME)
                .lockAtMostFor(Duration.ofMinutes(10))
                .task(lockConfigurationCaptor.getValue().task())
                .build());
    lockConfigurationCaptor.getValue().task().run();
    Mockito.verify(inboxSchedulerAdapterImpl).scheduleProcess();
  }
}
