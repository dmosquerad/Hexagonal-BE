package com.architecture.hexagonal.infrastructure.inbound.job.scheduled.inbox.executor.impl;

import com.architecture.hexagonal.domain.databuilder.model.vo.inbox.SchedulerInboxConfigurationVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.inbox.SchedulerInboxConfigurationVo;
import com.architecture.hexagonal.domain.port.out.configuration.SchedulerConfigurationPort;
import com.architecture.hexagonal.infrastructure.inbound.job.scheduled.inbox.adapter.impl.InboxSchedulerAdapterImpl;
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
  private InboxSchedulerImpl inboxSchedulerImpl;

  @BeforeEach
  void setUp() {
    inboxSchedulerImpl =
        new InboxSchedulerImpl(schedulerConfigurationPort, inboxSchedulerAdapterImpl);
  }

  @Test
  void configureTasksShouldRegisterProcessWithConfiguredInterval() {
    final SchedulerInboxConfigurationVo schedulerConfig =
        SchedulerInboxConfigurationVoTestDataBuilder.builder()
            .pollingInterval(Duration.ofSeconds(30))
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
    Mockito.verify(inboxSchedulerAdapterImpl).scheduleProcess();
  }

  @Test
  void scheduleProcessShouldDispatchInboxRetryCommand() {
    inboxSchedulerImpl.scheduleProcess();
    Mockito.verify(inboxSchedulerAdapterImpl).scheduleProcess();
  }
}
