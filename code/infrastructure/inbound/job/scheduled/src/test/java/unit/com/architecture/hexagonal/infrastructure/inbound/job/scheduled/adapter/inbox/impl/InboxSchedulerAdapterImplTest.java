package com.architecture.hexagonal.infrastructure.inbound.job.scheduled.adapter.inbox.impl;

import com.architecture.hexagonal.application.usecase.inbox.command.retry.impl.RetryInboxUseCaseImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class InboxSchedulerAdapterImplTest {

  @Mock private RetryInboxUseCaseImpl retryInboxUseCaseImpl;
  private InboxSchedulerAdapterImpl inboxSchedulerAdapterImpl;

  @BeforeEach
  void setUp() {
    inboxSchedulerAdapterImpl = new InboxSchedulerAdapterImpl(retryInboxUseCaseImpl);
  }

  @Test
  void scheduleProcessShouldExecuteInboxRetryUseCase() {
    inboxSchedulerAdapterImpl.scheduleProcess();

    Mockito.verify(retryInboxUseCaseImpl).execute();
  }
}
