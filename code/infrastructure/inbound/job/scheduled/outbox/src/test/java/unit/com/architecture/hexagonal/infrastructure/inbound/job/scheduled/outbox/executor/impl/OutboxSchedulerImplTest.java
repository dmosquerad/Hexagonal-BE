package com.architecture.hexagonal.infrastructure.inbound.job.scheduled.outbox.executor.impl;

import com.architecture.hexagonal.application.usecase.outbox.command.retry.RetryOutboxUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OutboxSchedulerImplTest {

  @Mock private RetryOutboxUseCase retryOutboxUseCase;

  @InjectMocks private OutboxSchedulerImpl outboxRetrySchedulerImpl;

  @Test
  void scheduleRetryShouldSendRetryOutboxCommand() {
    outboxRetrySchedulerImpl.scheduleRetry();

    Mockito.verify(retryOutboxUseCase).execute();
  }
}
