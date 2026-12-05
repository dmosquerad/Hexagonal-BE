package com.architecture.hexagonal.infrastructure.inbound.job.scheduled.outbox.adapter.impl;

import com.architecture.hexagonal.application.usecase.outbox.command.retry.RetryOutboxUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OutboxSchedulerAdapterImplTest {

  @InjectMocks private OutboxSchedulerAdapterImpl outboxSchedulerAdapter;

  @Mock private RetryOutboxUseCase retryOutboxUseCase;

  @Test
  void scheduleRetryShouldExecuteOutboxRetryUseCase() {
    outboxSchedulerAdapter.scheduleRetry();

    Mockito.verify(retryOutboxUseCase).execute();
  }
}
