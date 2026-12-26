package com.architecture.hexagonal.domain.exception;

import lombok.experimental.UtilityClass;

@UtilityClass
public class ExceptionMessage {
  public static final String NOT_FOUND_DATA_MESSAGE = "Not found data by uuid: ";
  public static final String INVALID_EMAIL_FORMAT = "Invalid email format: ";
  public static final String EMAIL_NO_ALLOWED_MESSAGE = "Email not allowed: ";
  public static final String IDEMPOTENCY_OPERATION_ALREADY_BEING_PROCESSED_MESSAGE =
      "Idempotency operation is already being processed: ";
  public static final String INVALID_ASYNCHRONOUS_IDEMPOTENCY_STATUS_MESSAGE =
      "Invalid asynchronous idempotency status for idempotency id: ";
  public static final String IDEMPOTENCY_REQUEST_MISMATCH_MESSAGE =
      "Idempotency key was already used with a different request body: ";
}
