package com.architecture.hexagonal.infrastructure.inbound.job.scheduled.outbox.adapter.impl;

import com.architecture.hexagonal.application.usecase.outbox.command.retry.RetryOutboxUseCase;
import com.architecture.hexagonal.infrastructure.inbound.job.scheduled.outbox.adapter.OutboxSchedulerAdapter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OutboxSchedulerAdapterImpl implements OutboxSchedulerAdapter {

  private final RetryOutboxUseCase retryOutboxUseCase;

  @Override
  public void scheduleRetry() {
    retryOutboxUseCase.execute();
  }
}
