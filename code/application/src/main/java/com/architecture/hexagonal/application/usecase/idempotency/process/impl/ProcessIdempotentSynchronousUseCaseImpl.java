package com.architecture.hexagonal.application.usecase.idempotency.process.impl;

import com.architecture.hexagonal.application.exception.IdempotencyInProgressException;
import com.architecture.hexagonal.application.logging.ApplicationLogMessage;
import com.architecture.hexagonal.application.model.command.idempotency.ExecuteIdempotentSynchronousCommand;
import com.architecture.hexagonal.application.port.in.command.CommandBus;
import com.architecture.hexagonal.application.service.idempotency.impl.IdempotencySynchronousServiceImpl;
import com.architecture.hexagonal.domain.annotation.ApplicationUseCase;
import com.architecture.hexagonal.domain.exception.ExceptionMessage;
import com.architecture.hexagonal.domain.exception.IdempotencyRequestMismatchException;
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
public class ProcessIdempotentSynchronousUseCaseImpl<B, T>
    implements CommandBus<ExecuteIdempotentSynchronousCommand<B, T>, Optional<T>> {

  private final IdempotencySynchronousServiceImpl idempotencySynchronousServiceImpl;

  @Override
  public Optional<T> execute(final @NonNull ExecuteIdempotentSynchronousCommand<B, T> command) {
    final UUID idempotencyId = command.requestSnapshot().idempotencyId();
    if (!idempotencySynchronousServiceImpl.reserve(command.requestSnapshot())) {
      final Optional<IdempotencyResult<T>> existingEntry =
          idempotencySynchronousServiceImpl.find(command.requestSnapshot(), command.resultType());
      if (existingEntry.isPresent()) {
        final IdempotencyResult<T> entry = existingEntry.get();

        if (IdempotencyClaimStatus.REQUEST_MISMATCH.equals(entry.value().status())) {
          throw new IdempotencyRequestMismatchException(
              ExceptionMessage.IDEMPOTENCY_REQUEST_MISMATCH_MESSAGE + idempotencyId);
        }

        if (IdempotencyClaimStatus.COMPLETED.equals(entry.value().status())) {
          log.warn(
              ApplicationLogMessage.IDEMPOTENCY_REQUEST_ALREADY_COMPLETED_LOG_MESSAGE,
              idempotencyId);
          return entry.value().result();
        }

        throw new IdempotencyInProgressException(
            idempotencyId, ExceptionMessage.IDEMPOTENCY_OPERATION_ALREADY_BEING_PROCESSED_MESSAGE);
      }
    }

    try {
      final T result = command.action().get();
      idempotencySynchronousServiceImpl.save(command.requestSnapshot(), result);
      return Optional.of(result);
    } catch (final Exception failure) {
      idempotencySynchronousServiceImpl.releaseReservationAfterFailure(
          command.requestSnapshot(), failure);
      throw failure;
    }
  }
}
