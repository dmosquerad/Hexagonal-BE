package com.architecture.hexagonal.application.service.idempotency.impl;

import com.architecture.hexagonal.domain.annotation.ApplicationService;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyResult;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencySynchronousRepositoryPort;
import java.util.Optional;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@ApplicationService
@RequiredArgsConstructor
public class IdempotencySynchronousServiceImpl {

  private final IdempotencySynchronousRepositoryPort idempotencySynchronousRepositoryPort;

  public <T> Optional<IdempotencyResult<T>> find(
      final @NonNull IdempotencyRequest<?> requestSnapshot, final @NonNull Class<T> resultType) {
    return idempotencySynchronousRepositoryPort.find(requestSnapshot, resultType);
  }

  public boolean reserve(final @NonNull IdempotencyRequest<?> requestSnapshot) {
    return idempotencySynchronousRepositoryPort.reserve(requestSnapshot);
  }

  public <T> void save(
      final @NonNull IdempotencyRequest<?> requestSnapshot, final @NonNull T result) {
    idempotencySynchronousRepositoryPort.save(requestSnapshot, result);
  }

  public void delete(final @NonNull IdempotencyRequest<?> requestSnapshot) {
    idempotencySynchronousRepositoryPort.delete(requestSnapshot);
  }

  public void releaseReservationAfterFailure(
      final @NonNull IdempotencyRequest<?> requestSnapshot,
      final @NonNull Exception actionFailure) {
    try {
      delete(requestSnapshot);
    } catch (final Exception releaseFailure) {
      actionFailure.addSuppressed(releaseFailure);
    }
  }
}
