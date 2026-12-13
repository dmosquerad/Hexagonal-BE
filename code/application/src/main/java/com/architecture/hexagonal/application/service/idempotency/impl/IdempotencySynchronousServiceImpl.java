package com.architecture.hexagonal.application.service.idempotency.impl;

import com.architecture.hexagonal.domain.annotation.ApplicationService;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequestSnapshot;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencySynchronousRepositoryPort;
import java.util.UUID;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@ApplicationService
@RequiredArgsConstructor
public class IdempotencySynchronousServiceImpl {

  private final IdempotencySynchronousRepositoryPort idempotencySynchronousRepositoryPort;

  public IdempotencyClaimStatus claim(
      final @NonNull UUID idempotencyId, final @NonNull String requestFingerprint) {
    return idempotencySynchronousRepositoryPort.claim(idempotencyId, requestFingerprint);
  }

  public void saveRequestSnapshot(
      final @NonNull UUID idempotencyId,
      final @NonNull String requestFingerprint,
      final @NonNull IdempotencyRequestSnapshot requestSnapshot) {
    idempotencySynchronousRepositoryPort.saveRequestSnapshot(
        idempotencyId, requestFingerprint, requestSnapshot);
  }

  public <T> void complete(
      final @NonNull UUID idempotencyId,
      final @NonNull String requestFingerprint,
      final @NonNull T result) {
    idempotencySynchronousRepositoryPort.complete(idempotencyId, requestFingerprint, result);
  }

  public <T> T getCompletedResult(
      final @NonNull UUID idempotencyId,
      final @NonNull String requestFingerprint,
      final @NonNull Class<T> resultType) {
    return idempotencySynchronousRepositoryPort.getCompletedResult(
        idempotencyId, requestFingerprint, resultType);
  }

  public void release(final @NonNull UUID idempotencyId, final @NonNull String requestFingerprint) {
    idempotencySynchronousRepositoryPort.release(idempotencyId, requestFingerprint);
  }
}
