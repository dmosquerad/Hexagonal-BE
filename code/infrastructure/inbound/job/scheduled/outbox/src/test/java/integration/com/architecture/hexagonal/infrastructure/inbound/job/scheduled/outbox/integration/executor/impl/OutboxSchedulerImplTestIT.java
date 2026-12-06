package com.architecture.hexagonal.infrastructure.inbound.job.scheduled.outbox.integration.executor.impl;

import com.architecture.hexagonal.domain.databuilder.model.vo.outbox.SchedulerOutboxConfigurationVoTestDataBuilder;
import com.architecture.hexagonal.domain.port.out.configuration.SchedulerConfigurationPort;
import com.architecture.hexagonal.domain.model.vo.outbox.SchedulerOutboxConfigurationVo;
import com.architecture.hexagonal.application.usecase.outbox.command.retry.impl.RetryOutboxUseCaseImpl;
import com.architecture.hexagonal.infrastructure.inbound.job.scheduled.outbox.config.TestApplication;
import com.architecture.hexagonal.infrastructure.inbound.job.scheduled.outbox.adapter.impl.OutboxSchedulerAdapterImpl;
import com.architecture.hexagonal.infrastructure.inbound.job.scheduled.outbox.executor.impl.OutboxSchedulerImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.time.Duration;

@SpringBootTest(classes = {TestApplication.class, OutboxSchedulerImpl.class})
class OutboxSchedulerImplTestIT {

    @Autowired
    private OutboxSchedulerImpl outboxSchedulerImpl;

    @MockitoBean
    private SchedulerConfigurationPort schedulerConfigurationPort;

    @MockitoBean
    private RetryOutboxUseCaseImpl retryOutboxUseCaseImpl;

    @MockitoBean
    private ScheduledTaskRegistrar scheduledTaskRegistrar;

    @MockitoSpyBean
    private OutboxSchedulerAdapterImpl outboxSchedulerAdapterImpl;

    @Test
    void shouldConfigureTasksWithCorrectInterval() {
        final SchedulerOutboxConfigurationVo schedulerConfig = SchedulerOutboxConfigurationVoTestDataBuilder.builder().build().schedulerOutboxConfigurationVo();

        Mockito.when(schedulerConfigurationPort.getOutboxScheduler()).thenReturn(schedulerConfig);

        outboxSchedulerImpl.configureTasks(scheduledTaskRegistrar);

        final ArgumentCaptor<Runnable> scheduleRetryCaptor = ArgumentCaptor.forClass(Runnable.class);
        final ArgumentCaptor<Duration> durationCaptor = ArgumentCaptor.forClass(Duration.class);

        Mockito.verify(scheduledTaskRegistrar).addFixedDelayTask(scheduleRetryCaptor.capture(), durationCaptor.capture());
        final Duration expectedDuration = schedulerConfig.pollingInterval();
        final Duration capturedDuration = durationCaptor.getValue();
        
        Assertions.assertEquals(expectedDuration, capturedDuration);

        Mockito.verify(schedulerConfigurationPort).getOutboxScheduler();

        scheduleRetryCaptor.getValue().run();
        Mockito.verify(retryOutboxUseCaseImpl).execute();
    }

    @Test
    void shouldDispatchRetryToRetryUseCase() {
        outboxSchedulerImpl.scheduleRetry();

        Mockito.verify(retryOutboxUseCaseImpl).execute();
    }
}
