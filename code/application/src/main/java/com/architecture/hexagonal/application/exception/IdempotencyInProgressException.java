package com.architecture.hexagonal.application.exception;

import com.architecture.hexagonal.domain.exception.DomainException;
import com.architecture.hexagonal.domain.model.vo.exception.FailureType;
import java.util.UUID;

public class IdempotencyInProgressException extends DomainException {

  public IdempotencyInProgressException(final UUID idempotencyId, final String message) {
    super(message + idempotencyId, FailureType.RETRYABLE);
  }
}
