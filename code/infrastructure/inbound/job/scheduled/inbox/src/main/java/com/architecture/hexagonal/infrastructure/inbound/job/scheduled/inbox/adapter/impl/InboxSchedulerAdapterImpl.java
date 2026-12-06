package com.architecture.hexagonal.infrastructure.inbound.job.scheduled.inbox.adapter.impl;

import com.architecture.hexagonal.application.usecase.inbox.command.retry.impl.RetryInboxUseCaseImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InboxSchedulerAdapterImpl {

  private final RetryInboxUseCaseImpl retryInboxUseCaseImpl;

  public void scheduleProcess() {
    retryInboxUseCaseImpl.execute();
  }
}
