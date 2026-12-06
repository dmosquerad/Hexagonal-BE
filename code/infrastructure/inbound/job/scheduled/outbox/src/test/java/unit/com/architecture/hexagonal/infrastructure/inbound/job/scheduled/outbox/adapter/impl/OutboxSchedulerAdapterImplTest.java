package com.architecture.hexagonal.infrastructure.inbound.job.scheduled.outbox.adapter.impl;

import com.architecture.hexagonal.application.usecase.outbox.command.retry.impl.RetryOutboxUseCaseImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OutboxSchedulerAdapterImplTest {

  @Mock private RetryOutboxUseCaseImpl retryOutboxUseCaseImpl;
  private OutboxSchedulerAdapterImpl outboxSchedulerAdapterImpl;

  @BeforeEach
  void setUp() {
    outboxSchedulerAdapterImpl = new OutboxSchedulerAdapterImpl(retryOutboxUseCaseImpl);
  }

  @Test
  void scheduleRetryShouldExecuteOutboxRetryUseCase() {
    outboxSchedulerAdapterImpl.scheduleRetry();

    Mockito.verify(retryOutboxUseCaseImpl).execute();
  }
}
