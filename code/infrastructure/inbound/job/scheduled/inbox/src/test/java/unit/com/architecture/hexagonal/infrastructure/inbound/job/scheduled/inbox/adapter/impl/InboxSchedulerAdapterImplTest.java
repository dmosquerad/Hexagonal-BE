package com.architecture.hexagonal.infrastructure.inbound.job.scheduled.inbox.adapter.impl;

import com.architecture.hexagonal.application.usecase.inbox.command.retry.RetryInboxUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class InboxSchedulerAdapterImplTest {

  @InjectMocks private InboxSchedulerAdapterImpl inboxSchedulerAdapter;

  @Mock private RetryInboxUseCase retryInboxUseCase;

  @Test
  void scheduleProcessShouldExecuteInboxRetryUseCase() {
    inboxSchedulerAdapter.scheduleProcess();

    Mockito.verify(retryInboxUseCase).execute();
  }
}
