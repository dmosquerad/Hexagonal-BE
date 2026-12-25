package com.architecture.hexagonal.application.logging;

import lombok.experimental.UtilityClass;

@UtilityClass
public class ApplicationLogMessage {

  public static final String EVENT_PUBLISH_FAILURE_LOG_MESSAGE = "{} failed handling {} ({})";
  public static final String IDEMPOTENCY_REQUEST_ALREADY_COMPLETED_LOG_MESSAGE =
      "Idempotency request {} is already completed";
}
