package com.architecture.hexagonal.domain.exception;

import com.architecture.hexagonal.domain.model.vo.exception.FailureType;

public class InvalidIdempotencyStatusException extends DomainException {

  public InvalidIdempotencyStatusException(final String message) {
    super(message, FailureType.RETRYABLE);
  }
}
