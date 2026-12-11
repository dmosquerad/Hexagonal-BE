package com.architecture.hexagonal.domain.exception;

import com.architecture.hexagonal.domain.model.vo.exception.FailureType;

public class IdempotencyRequestConflictException extends DomainException {

  public IdempotencyRequestConflictException(final String message) {
    super(message, FailureType.NON_RETRYABLE);
  }
}
