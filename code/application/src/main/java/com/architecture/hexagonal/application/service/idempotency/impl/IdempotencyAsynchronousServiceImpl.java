package com.architecture.hexagonal.application.service.idempotency.impl;

import com.architecture.hexagonal.domain.annotation.ApplicationService;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencyAsynchronousRepositoryPort;
import java.util.UUID;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@ApplicationService
@RequiredArgsConstructor
public class IdempotencyAsynchronousServiceImpl {

  private final IdempotencyAsynchronousRepositoryPort idempotencyAsynchronousRepositoryPort;

  public IdempotencyClaimStatus claim(final @NonNull UUID idempotencyId) {
    return idempotencyAsynchronousRepositoryPort.claim(idempotencyId);
  }

  public void complete(final @NonNull UUID idempotencyId) {
    idempotencyAsynchronousRepositoryPort.complete(idempotencyId);
  }

  public void release(final @NonNull UUID idempotencyId) {
    idempotencyAsynchronousRepositoryPort.release(idempotencyId);
  }
}
