package com.architecture.hexagonal.infrastructure.inbound.job.scheduled.inbox.adapter.impl;

import com.architecture.hexagonal.application.usecase.inbox.command.retry.impl.RetryInboxUseCaseImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class InboxSchedulerAdapterImplTest {

  @InjectMocks private InboxSchedulerAdapterImpl inboxSchedulerAdapterImpl;

  @Mock private RetryInboxUseCaseImpl retryInboxUseCaseImpl;

  @Test
  void scheduleProcessShouldExecuteInboxRetryUseCase() {
    inboxSchedulerAdapterImpl.scheduleProcess();

    Mockito.verify(retryInboxUseCaseImpl).execute();
  }
}
