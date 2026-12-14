package com.architecture.hexagonal.application.service.idempotency.impl;

import com.architecture.hexagonal.domain.annotation.ApplicationService;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencySynchronousRepositoryPort;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@ApplicationService
@RequiredArgsConstructor
public class IdempotencySynchronousServiceImpl {

  private final IdempotencySynchronousRepositoryPort idempotencySynchronousRepositoryPort;

  public IdempotencyClaimStatus claim(final @NonNull IdempotencyRequest requestSnapshot) {
    return idempotencySynchronousRepositoryPort.claim(requestSnapshot);
  }

  public void saveRequestSnapshot(final @NonNull IdempotencyRequest requestSnapshot) {
    idempotencySynchronousRepositoryPort.saveRequestSnapshot(requestSnapshot);
  }

  public <T> void complete(
      final @NonNull IdempotencyRequest requestSnapshot, final @NonNull T result) {
    idempotencySynchronousRepositoryPort.complete(requestSnapshot, result);
  }

  public <T> T getCompletedResult(
      final @NonNull IdempotencyRequest requestSnapshot, final @NonNull Class<T> resultType) {
    return idempotencySynchronousRepositoryPort.getCompletedResult(requestSnapshot, resultType);
  }

  public void release(final @NonNull IdempotencyRequest requestSnapshot) {
    idempotencySynchronousRepositoryPort.release(requestSnapshot);
  }
}
