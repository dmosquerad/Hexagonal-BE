package com.architecture.hexagonal.application.exception;

import com.architecture.hexagonal.domain.exception.DomainException;
import com.architecture.hexagonal.domain.exception.ExceptionMessage;
import com.architecture.hexagonal.domain.model.vo.exception.FailureType;
import java.util.UUID;

public class IdempotencyInProgressException extends DomainException {

  public IdempotencyInProgressException(final UUID idempotencyId) {
    super(
        ExceptionMessage.ASYNCHRONOUS_OPERATION_ALREADY_BEING_PROCESSED_MESSAGE + idempotencyId,
        FailureType.RETRYABLE);
  }
}
