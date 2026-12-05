package com.architecture.hexagonal.infrastructure.inbound.job.scheduled.outbox.adapter;

public interface OutboxSchedulerAdapter {

  void scheduleRetry();
}
