package com.architecture.hexagonal.infrastructure.inbound.job.scheduled.naming;

import lombok.experimental.UtilityClass;

@UtilityClass
public class SchedulerLockNames {

  public static final String INBOX_SCHEDULER_NAME = "inboxScheduler";
  public static final String OUTBOX_SCHEDULER_NAME = "outboxScheduler";
}
