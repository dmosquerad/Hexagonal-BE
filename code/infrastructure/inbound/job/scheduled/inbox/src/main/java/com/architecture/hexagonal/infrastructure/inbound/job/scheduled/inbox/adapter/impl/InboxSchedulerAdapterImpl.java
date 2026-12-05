package com.architecture.hexagonal.infrastructure.inbound.job.scheduled.inbox.adapter.impl;

import com.architecture.hexagonal.application.usecase.inbox.command.retry.RetryInboxUseCase;
import com.architecture.hexagonal.infrastructure.inbound.job.scheduled.inbox.adapter.InboxSchedulerAdapter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InboxSchedulerAdapterImpl implements InboxSchedulerAdapter {

  private final RetryInboxUseCase retryInboxUseCase;

  @Override
  public void scheduleProcess() {
    retryInboxUseCase.execute();
  }
}
