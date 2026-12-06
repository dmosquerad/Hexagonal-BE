package com.architecture.hexagonal.infrastructure.inbound.job.scheduled.outbox.executor.impl;

import com.architecture.hexagonal.domain.databuilder.model.vo.outbox.SchedulerOutboxConfigurationVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.outbox.SchedulerOutboxConfigurationVo;
import com.architecture.hexagonal.domain.port.out.configuration.SchedulerConfigurationPort;
import com.architecture.hexagonal.infrastructure.inbound.job.scheduled.outbox.adapter.impl.OutboxSchedulerAdapterImpl;
import java.time.Duration;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;

@ExtendWith(MockitoExtension.class)
class OutboxSchedulerImplTest {

  @Mock private OutboxSchedulerAdapterImpl outboxSchedulerAdapterImpl;
  @InjectMocks private OutboxSchedulerImpl outboxSchedulerImpl;
  @Mock private SchedulerConfigurationPort schedulerConfigurationPort;
  @Mock private ScheduledTaskRegistrar scheduledTaskRegistrar;

  @Test
  void configureTasksShouldRegisterRetryWithConfiguredInterval() {
    final SchedulerOutboxConfigurationVo schedulerConfig =
        SchedulerOutboxConfigurationVoTestDataBuilder.builder()
            .pollingInterval(Duration.ofSeconds(30))
            .build()
            .schedulerOutboxConfigurationVo();
    Mockito.when(schedulerConfigurationPort.getOutboxScheduler()).thenReturn(schedulerConfig);

    outboxSchedulerImpl.configureTasks(scheduledTaskRegistrar);

    final ArgumentCaptor<Runnable> retryCaptor = ArgumentCaptor.forClass(Runnable.class);
    final ArgumentCaptor<Duration> intervalCaptor = ArgumentCaptor.forClass(Duration.class);
    Mockito.verify(scheduledTaskRegistrar)
        .addFixedDelayTask(retryCaptor.capture(), intervalCaptor.capture());
    Assertions.assertThat(intervalCaptor.getValue()).isEqualTo(Duration.ofSeconds(30));
    Mockito.verify(schedulerConfigurationPort).getOutboxScheduler();

    retryCaptor.getValue().run();
    Mockito.verify(outboxSchedulerAdapterImpl).scheduleRetry();
  }

  @Test
  void scheduleRetryShouldSendRetryOutboxCommand() {
    outboxSchedulerImpl.scheduleRetry();

    Mockito.verify(outboxSchedulerAdapterImpl).scheduleRetry();
  }
}
