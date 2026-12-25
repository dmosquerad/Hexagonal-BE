package com.architecture.hexagonal.domain.exception;

import com.architecture.hexagonal.domain.model.vo.exception.FailureType;

public class IdempotencyRequestMismatchException extends DomainException {

  public IdempotencyRequestMismatchException(final String message) {
    super(message, FailureType.NON_RETRYABLE);
  }
}
