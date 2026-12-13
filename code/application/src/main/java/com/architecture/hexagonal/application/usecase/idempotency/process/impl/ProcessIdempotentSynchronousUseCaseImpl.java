package com.architecture.hexagonal.application.usecase.idempotency.process.impl;

import com.architecture.hexagonal.application.exception.IdempotencyInProgressException;
import com.architecture.hexagonal.application.model.command.idempotency.ExecuteIdempotentSynchronousCommand;
import com.architecture.hexagonal.application.port.in.command.CommandBus;
import com.architecture.hexagonal.application.service.idempotency.impl.IdempotencySynchronousServiceImpl;
import com.architecture.hexagonal.domain.annotation.ApplicationUseCase;
import com.architecture.hexagonal.domain.exception.ExceptionMessage;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import java.util.UUID;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@ApplicationUseCase
@RequiredArgsConstructor
public class ProcessIdempotentSynchronousUseCaseImpl
    implements CommandBus<ExecuteIdempotentSynchronousCommand<?>, Object> {

  private final IdempotencySynchronousServiceImpl idempotencySynchronousServiceImpl;

  @Override
  public Object execute(final @NonNull ExecuteIdempotentSynchronousCommand<?> command) {
    final UUID idempotencyId = command.idempotencyId();
    final IdempotencyClaimStatus claimStatus =
        idempotencySynchronousServiceImpl.claim(idempotencyId, command.requestFingerprint());
    if (IdempotencyClaimStatus.PROCESSING.equals(claimStatus)) {
      throw new IdempotencyInProgressException(
          idempotencyId, ExceptionMessage.SYNCHRONOUS_OPERATION_ALREADY_BEING_PROCESSED_MESSAGE);
    }
    if (IdempotencyClaimStatus.COMPLETED.equals(claimStatus)) {
      return idempotencySynchronousServiceImpl.getCompletedResult(
          idempotencyId, command.requestFingerprint(), command.resultType());
    }
    if (!IdempotencyClaimStatus.CLAIMED.equals(claimStatus)) {
      throw new IllegalStateException(
          ExceptionMessage.UNSUPPORTED_IDEMPOTENCY_CLAIM_STATUS_MESSAGE + claimStatus);
    }

    try {
      idempotencySynchronousServiceImpl.saveRequestSnapshot(
          idempotencyId, command.requestFingerprint(), command.requestSnapshot());
      final Object result = command.action().get();
      idempotencySynchronousServiceImpl.complete(
          idempotencyId, command.requestFingerprint(), result);
      return result;
    } catch (final Exception failure) {
      try {
        idempotencySynchronousServiceImpl.release(idempotencyId, command.requestFingerprint());
      } catch (final Exception releaseFailure) {
        failure.addSuppressed(releaseFailure);
      }
      throw failure;
    }
  }
}
