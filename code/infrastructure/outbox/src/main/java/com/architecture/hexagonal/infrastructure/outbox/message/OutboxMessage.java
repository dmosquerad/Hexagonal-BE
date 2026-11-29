package com.architecture.hexagonal.infrastructure.outbox.message;

import lombok.experimental.UtilityClass;

@UtilityClass
public class OutboxMessage {

  public static final String UNSUPPORTED_AGGREGATE_TYPE = "Unsupported aggregate type: ";
  public static final String UNSUPPORTED_USER_ACTION = "Unsupported user action: ";
}
