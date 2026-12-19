package com.architecture.hexagonal.domain.exception;

import lombok.experimental.UtilityClass;

@UtilityClass
public class ExceptionMessage {
  public static final String NOT_FOUND_DATA_MESSAGE = "Not found data by uuid: ";
  public static final String INVALID_EMAIL_FORMAT = "Invalid email format: ";
  public static final String EMAIL_NO_ALLOWED_MESSAGE = "Email not allowed: ";
  public static final String UNSUPPORTED_IDEMPOTENCY_CLAIM_STATUS_MESSAGE =
      "Unsupported idempotency claim status: ";
  public static final String ASYNCHRONOUS_OPERATION_ALREADY_BEING_PROCESSED_MESSAGE =
      "Asynchronous operation is already being processed: ";
  public static final String SYNCHRONOUS_OPERATION_ALREADY_BEING_PROCESSED_MESSAGE =
      "Synchronous operation is already being processed: ";
  public static final String IDEMPOTENCY_REQUEST_CONFLICT_MESSAGE =
      "Idempotency key was already used with a different request";
}
