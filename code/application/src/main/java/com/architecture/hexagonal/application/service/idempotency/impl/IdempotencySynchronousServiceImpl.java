package com.architecture.hexagonal.application.service.idempotency.impl;

import com.architecture.hexagonal.domain.annotation.ApplicationService;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencySynchronousRepositoryPort;
import java.util.UUID;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@ApplicationService
@RequiredArgsConstructor
public class IdempotencySynchronousServiceImpl {

  private final IdempotencySynchronousRepositoryPort idempotencySynchronousRepositoryPort;

  public IdempotencyClaimStatus claim(
      final @NonNull UUID idempotencyId, final @NonNull IdempotencyRequest requestSnapshot) {
    return idempotencySynchronousRepositoryPort.claim(idempotencyId, requestSnapshot);
  }

  public void saveRequestSnapshot(
      final @NonNull UUID idempotencyId, final @NonNull IdempotencyRequest requestSnapshot) {
    idempotencySynchronousRepositoryPort.saveRequestSnapshot(idempotencyId, requestSnapshot);
  }

  public <T> void complete(
      final @NonNull UUID idempotencyId,
      final @NonNull IdempotencyRequest requestSnapshot,
      final @NonNull T result) {
    idempotencySynchronousRepositoryPort.complete(idempotencyId, requestSnapshot, result);
  }

  public <T> T getCompletedResult(
      final @NonNull UUID idempotencyId,
      final @NonNull IdempotencyRequest requestSnapshot,
      final @NonNull Class<T> resultType) {
    return idempotencySynchronousRepositoryPort.getCompletedResult(
        idempotencyId, requestSnapshot, resultType);
  }

  public void release(
      final @NonNull UUID idempotencyId, final @NonNull IdempotencyRequest requestSnapshot) {
    idempotencySynchronousRepositoryPort.release(idempotencyId, requestSnapshot);
  }
}
