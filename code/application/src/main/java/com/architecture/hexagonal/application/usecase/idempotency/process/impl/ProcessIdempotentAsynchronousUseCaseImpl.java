package com.architecture.hexagonal.application.usecase.idempotency.process.impl;

import com.architecture.hexagonal.application.exception.IdempotencyInProgressException;
import com.architecture.hexagonal.application.model.command.idempotency.ExecuteIdempotentAsynchronousCommand;
import com.architecture.hexagonal.application.port.in.command.CommandBus;
import com.architecture.hexagonal.application.service.idempotency.impl.IdempotencyAsynchronousServiceImpl;
import com.architecture.hexagonal.domain.annotation.ApplicationUseCase;
import com.architecture.hexagonal.domain.exception.ExceptionMessage;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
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
    final IdempotencyClaimStatus claimStatus =
        idempotencyAsynchronousServiceImpl.claim(idempotencyId);

    if (IdempotencyClaimStatus.COMPLETED.equals(claimStatus)) {
      log.info("Asynchronous idempotency request {} is already completed", idempotencyId);
      return null;
    }

    if (IdempotencyClaimStatus.PROCESSING.equals(claimStatus)) {
      throw new IdempotencyInProgressException(
          idempotencyId, ExceptionMessage.ASYNCHRONOUS_OPERATION_ALREADY_BEING_PROCESSED_MESSAGE);
    }

    try {
      command.action().run();
    } catch (final Exception failure) {
      try {
        idempotencyAsynchronousServiceImpl.release(idempotencyId);
      } catch (final Exception releaseFailure) {
        failure.addSuppressed(releaseFailure);
      }
      throw failure;
    }
    idempotencyAsynchronousServiceImpl.complete(idempotencyId);
    return null;
  }
}
