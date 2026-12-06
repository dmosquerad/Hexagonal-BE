package com.architecture.hexagonal.infrastructure.inbound.job.scheduled.executor.outbox.impl;

import com.architecture.hexagonal.domain.databuilder.model.vo.outbox.SchedulerOutboxConfigurationVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.scheduler.SchedulerLockConfigurationVo;
import com.architecture.hexagonal.domain.port.out.configuration.SchedulerConfigurationPort;
import com.architecture.hexagonal.domain.model.vo.outbox.SchedulerOutboxConfigurationVo;
import com.architecture.hexagonal.domain.port.out.repository.scheduler.SchedulerLockPort;
import com.architecture.hexagonal.application.usecase.outbox.command.retry.impl.RetryOutboxUseCaseImpl;
import com.architecture.hexagonal.infrastructure.inbound.job.scheduled.adapter.outbox.impl.OutboxSchedulerAdapterImpl;
import com.architecture.hexagonal.infrastructure.inbound.job.scheduled.config.TestApplication;
import com.architecture.hexagonal.infrastructure.inbound.job.scheduled.naming.SchedulerLockNames;
import org.junit.jupiter.api.BeforeEach;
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

@SpringBootTest(
    classes = {TestApplication.class, OutboxSchedulerImpl.class, OutboxSchedulerAdapterImpl.class})
class OutboxSchedulerImplTestIT {

    @Autowired
    private OutboxSchedulerImpl outboxSchedulerImpl;

    @MockitoBean
    private SchedulerConfigurationPort schedulerConfigurationPort;

    @MockitoBean
    private SchedulerLockPort schedulerLockPort;

    @MockitoBean
    private RetryOutboxUseCaseImpl retryOutboxUseCaseImpl;

    @MockitoBean
    private ScheduledTaskRegistrar scheduledTaskRegistrar;

    @MockitoSpyBean
    private OutboxSchedulerAdapterImpl outboxSchedulerAdapterImpl;

    private ArgumentCaptor<SchedulerLockConfigurationVo> lockConfigurationCaptor;

    @BeforeEach
    void setUp() {
        lockConfigurationCaptor = ArgumentCaptor.forClass(SchedulerLockConfigurationVo.class);
    }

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
        Mockito.verify(schedulerLockPort)
                .executeWithLock(lockConfigurationCaptor.capture());
        Assertions.assertEquals(
                SchedulerLockConfigurationVo.builder()
                        .schedulerName(SchedulerLockNames.OUTBOX_SCHEDULER_NAME)
                        .lockAtMostFor(schedulerConfig.lockAtMostFor())
                        .task(lockConfigurationCaptor.getValue().task())
                        .build(),
                lockConfigurationCaptor.getValue());
        lockConfigurationCaptor.getValue().task().run();
        Mockito.verify(retryOutboxUseCaseImpl).execute();
    }

    @Test
    void shouldDispatchRetryToRetryUseCase() {
        final SchedulerOutboxConfigurationVo schedulerConfig = SchedulerOutboxConfigurationVoTestDataBuilder.builder()
                .build().schedulerOutboxConfigurationVo();
        Mockito.when(schedulerConfigurationPort.getOutboxScheduler()).thenReturn(schedulerConfig);

        outboxSchedulerImpl.scheduleRetry();

        Mockito.verify(schedulerLockPort)
                .executeWithLock(lockConfigurationCaptor.capture());
        Assertions.assertEquals(
                SchedulerLockConfigurationVo.builder()
                        .schedulerName(SchedulerLockNames.OUTBOX_SCHEDULER_NAME)
                        .lockAtMostFor(schedulerConfig.lockAtMostFor())
                        .task(lockConfigurationCaptor.getValue().task())
                        .build(),
                lockConfigurationCaptor.getValue());
        lockConfigurationCaptor.getValue().task().run();
        Mockito.verify(retryOutboxUseCaseImpl).execute();
    }
}
