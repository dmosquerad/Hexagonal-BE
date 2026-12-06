package com.architecture.hexagonal.infrastructure.inbound.job.scheduled.executor.inbox.impl;

import com.architecture.hexagonal.domain.databuilder.model.vo.inbox.SchedulerInboxConfigurationVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.scheduler.SchedulerLockConfigurationVo;
import com.architecture.hexagonal.domain.port.out.configuration.SchedulerConfigurationPort;
import com.architecture.hexagonal.domain.port.out.repository.scheduler.SchedulerLockPort;
import com.architecture.hexagonal.application.usecase.inbox.command.retry.impl.RetryInboxUseCaseImpl;
import com.architecture.hexagonal.domain.model.vo.inbox.SchedulerInboxConfigurationVo;
import com.architecture.hexagonal.infrastructure.inbound.job.scheduled.adapter.inbox.impl.InboxSchedulerAdapterImpl;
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
    classes = {TestApplication.class, InboxSchedulerImpl.class, InboxSchedulerAdapterImpl.class})
class InboxSchedulerImplTestIT {

    @Autowired
    private InboxSchedulerImpl inboxSchedulerImpl;

    @MockitoBean
    private SchedulerConfigurationPort schedulerConfigurationPort;

    @MockitoBean
    private SchedulerLockPort schedulerLockPort;

    @MockitoBean
    private ScheduledTaskRegistrar scheduledTaskRegistrar;

    @MockitoBean
    private RetryInboxUseCaseImpl retryInboxUseCaseImpl;

    @MockitoSpyBean
    private InboxSchedulerAdapterImpl inboxSchedulerAdapterImpl;

    private ArgumentCaptor<SchedulerLockConfigurationVo> lockConfigurationCaptor;

    @BeforeEach
    void setUp() {
        lockConfigurationCaptor = ArgumentCaptor.forClass(SchedulerLockConfigurationVo.class);
    }

    @Test
    void shouldConfigureTasksWithCorrectInterval() {
        final SchedulerInboxConfigurationVo schedulerConfig = SchedulerInboxConfigurationVoTestDataBuilder.builder().build().schedulerInboxConfigurationVo();

        Mockito.when(schedulerConfigurationPort.getInboxScheduler()).thenReturn(schedulerConfig);

        inboxSchedulerImpl.configureTasks(scheduledTaskRegistrar);

        final ArgumentCaptor<Runnable> scheduleProcessCaptor = ArgumentCaptor.forClass(Runnable.class);
        final ArgumentCaptor<Duration> durationCaptor = ArgumentCaptor.forClass(Duration.class);

        Mockito.verify(scheduledTaskRegistrar).addFixedDelayTask(scheduleProcessCaptor.capture(), durationCaptor.capture());
        final Duration expectedDuration = schedulerConfig.pollingInterval();
        final Duration capturedDuration = durationCaptor.getValue();
        
        Assertions.assertEquals(expectedDuration, capturedDuration);

        Mockito.verify(schedulerConfigurationPort).getInboxScheduler();

        scheduleProcessCaptor.getValue().run();
        Mockito.verify(schedulerLockPort)
                .executeWithLock(lockConfigurationCaptor.capture());
        Assertions.assertEquals(
                SchedulerLockConfigurationVo.builder()
                        .schedulerName(SchedulerLockNames.INBOX_SCHEDULER_NAME)
                        .lockAtMostFor(schedulerConfig.lockAtMostFor())
                        .task(lockConfigurationCaptor.getValue().task())
                        .build(),
                lockConfigurationCaptor.getValue());
        lockConfigurationCaptor.getValue().task().run();
        Mockito.verify(retryInboxUseCaseImpl).execute();
    }

    @Test
    void shouldDispatchProcessToRetryUseCase() {
        final SchedulerInboxConfigurationVo schedulerConfig = SchedulerInboxConfigurationVoTestDataBuilder.builder()
                .build().schedulerInboxConfigurationVo();
        Mockito.when(schedulerConfigurationPort.getInboxScheduler()).thenReturn(schedulerConfig);

        inboxSchedulerImpl.scheduleProcess();

        Mockito.verify(schedulerLockPort)
                .executeWithLock(lockConfigurationCaptor.capture());
        Assertions.assertEquals(
                SchedulerLockConfigurationVo.builder()
                        .schedulerName(SchedulerLockNames.INBOX_SCHEDULER_NAME)
                        .lockAtMostFor(schedulerConfig.lockAtMostFor())
                        .task(lockConfigurationCaptor.getValue().task())
                        .build(),
                lockConfigurationCaptor.getValue());
        lockConfigurationCaptor.getValue().task().run();
        Mockito.verify(retryInboxUseCaseImpl).execute();
    }
}
