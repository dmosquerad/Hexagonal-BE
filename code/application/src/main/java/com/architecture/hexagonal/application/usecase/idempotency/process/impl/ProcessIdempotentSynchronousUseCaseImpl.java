package com.architecture.hexagonal.application.usecase.idempotency.process.impl;

import com.architecture.hexagonal.application.exception.IdempotencyInProgressException;
import com.architecture.hexagonal.application.model.command.idempotency.ExecuteIdempotentSynchronousCommand;
import com.architecture.hexagonal.application.port.in.command.CommandBus;
import com.architecture.hexagonal.application.service.idempotency.impl.IdempotencySynchronousServiceImpl;
import com.architecture.hexagonal.domain.annotation.ApplicationUseCase;
import com.architecture.hexagonal.domain.exception.ExceptionMessage;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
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
    final IdempotencyClaimStatus claimStatus =
        idempotencySynchronousServiceImpl.claim(command.requestSnapshot(), command.resultType());

    if (IdempotencyClaimStatus.COMPLETED.equals(claimStatus)) {
      log.info("Synchronous idempotency request {} is already completed", idempotencyId);
      return idempotencySynchronousServiceImpl.getCompletedResult(
          command.requestSnapshot(), command.resultType());
    }

    if (IdempotencyClaimStatus.PROCESSING.equals(claimStatus)) {
      throw new IdempotencyInProgressException(
          idempotencyId, ExceptionMessage.SYNCHRONOUS_OPERATION_ALREADY_BEING_PROCESSED_MESSAGE);
    }

    try {
      final T result = command.action().get();
      idempotencySynchronousServiceImpl.complete(command.requestSnapshot(), result);
      return Optional.of(result);
    } catch (final Exception failure) {
      try {
        idempotencySynchronousServiceImpl.release(command.requestSnapshot());
      } catch (final Exception releaseFailure) {
        failure.addSuppressed(releaseFailure);
      }
      throw failure;
    }
  }
}
