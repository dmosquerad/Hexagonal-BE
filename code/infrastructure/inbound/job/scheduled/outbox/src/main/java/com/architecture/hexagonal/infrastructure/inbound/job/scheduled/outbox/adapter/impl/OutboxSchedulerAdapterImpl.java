package com.architecture.hexagonal.infrastructure.inbound.job.scheduled.outbox.adapter.impl;

import com.architecture.hexagonal.application.usecase.outbox.command.retry.impl.RetryOutboxUseCaseImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OutboxSchedulerAdapterImpl {

  private final RetryOutboxUseCaseImpl retryOutboxUseCaseImpl;

  public void scheduleRetry() {
    retryOutboxUseCaseImpl.execute();
  }
}
