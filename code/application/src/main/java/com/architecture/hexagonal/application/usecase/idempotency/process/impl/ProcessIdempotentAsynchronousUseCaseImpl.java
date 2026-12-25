package com.architecture.hexagonal.application.usecase.idempotency.process.impl;

import com.architecture.hexagonal.application.exception.IdempotencyInProgressException;
import com.architecture.hexagonal.application.logging.ApplicationLogMessage;
import com.architecture.hexagonal.application.model.command.idempotency.ExecuteIdempotentAsynchronousCommand;
import com.architecture.hexagonal.application.port.in.command.CommandBus;
import com.architecture.hexagonal.application.service.idempotency.impl.IdempotencyAsynchronousServiceImpl;
import com.architecture.hexagonal.domain.annotation.ApplicationUseCase;
import com.architecture.hexagonal.domain.exception.ExceptionMessage;
import com.architecture.hexagonal.domain.exception.InvalidIdempotencyStatusException;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyResult;
import java.util.Optional;
import java.util.UUID;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@ApplicationUseCase
@RequiredArgsConstructor
@Slf4j
public class ProcessIdempotentAsynchronousUseCaseImpl
    implements CommandBus<ExecuteIdempotentAsynchronousCommand, Void> {

  private final IdempotencyAsynchronousServiceImpl idempotencyAsynchronousServiceImpl;

  @Override
  public Void execute(final @NonNull ExecuteIdempotentAsynchronousCommand command) {
    final UUID idempotencyId = command.idempotencyId();
    final Optional<IdempotencyResult<Void>> existingEntry =
        idempotencyAsynchronousServiceImpl.reserve(idempotencyId)
            ? Optional.empty()
            : idempotencyAsynchronousServiceImpl.find(idempotencyId);
    if (existingEntry.isPresent()) {
      final IdempotencyResult<Void> entry = existingEntry.get();

      if (IdempotencyClaimStatus.REQUEST_MISMATCH.equals(entry.value().status())) {
        throw new InvalidIdempotencyStatusException(
            ExceptionMessage.INVALID_ASYNCHRONOUS_IDEMPOTENCY_STATUS_MESSAGE + idempotencyId);
      }

      if (IdempotencyClaimStatus.COMPLETED.equals(entry.value().status())) {
        log.warn(
            ApplicationLogMessage.IDEMPOTENCY_REQUEST_ALREADY_COMPLETED_LOG_MESSAGE, idempotencyId);
        return null;
      }

      throw new IdempotencyInProgressException(
          idempotencyId, ExceptionMessage.IDEMPOTENCY_OPERATION_ALREADY_BEING_PROCESSED_MESSAGE);
    }

    try {
      command.action().run();
    } catch (final Exception failure) {
      idempotencyAsynchronousServiceImpl.releaseReservationAfterFailure(idempotencyId, failure);
      throw failure;
    }
    idempotencyAsynchronousServiceImpl.save(idempotencyId);
    return null;
  }
}
