package com.architecture.hexagonal.application.service.idempotency.impl;

import com.architecture.hexagonal.domain.annotation.ApplicationService;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyResult;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencyAsynchronousRepositoryPort;
import java.util.Optional;
import java.util.UUID;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@ApplicationService
@RequiredArgsConstructor
public class IdempotencyAsynchronousServiceImpl {

  private final IdempotencyAsynchronousRepositoryPort idempotencyAsynchronousRepositoryPort;

  public Optional<IdempotencyResult<Void>> find(final @NonNull UUID idempotencyId) {
    return idempotencyAsynchronousRepositoryPort.find(idempotencyId);
  }

  public boolean reserve(final @NonNull UUID idempotencyId) {
    return idempotencyAsynchronousRepositoryPort.reserve(idempotencyId);
  }

  public void save(final @NonNull UUID idempotencyId) {
    idempotencyAsynchronousRepositoryPort.save(idempotencyId);
  }

  public void delete(final @NonNull UUID idempotencyId) {
    idempotencyAsynchronousRepositoryPort.delete(idempotencyId);
  }

  public void releaseReservationAfterFailure(
      final @NonNull UUID idempotencyId, final @NonNull Exception actionFailure) {
    try {
      delete(idempotencyId);
    } catch (final Exception releaseFailure) {
      actionFailure.addSuppressed(releaseFailure);
    }
  }
}
