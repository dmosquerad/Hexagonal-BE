package com.architecture.hexagonal.application.service.idempotency.impl;

import com.architecture.hexagonal.domain.annotation.ApplicationService;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencyRepositoryWritePort;
import java.util.UUID;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@ApplicationService
@RequiredArgsConstructor
public class IdempotencyServiceImpl {

  private final IdempotencyRepositoryWritePort idempotencyRepositoryWritePort;

  public IdempotencyClaimStatus claim(final @NonNull UUID idempotencyId) {
    return idempotencyRepositoryWritePort.claim(idempotencyId);
  }

  public void complete(final @NonNull UUID idempotencyId) {
    idempotencyRepositoryWritePort.complete(idempotencyId);
  }

  public void release(final @NonNull UUID idempotencyId) {
    idempotencyRepositoryWritePort.release(idempotencyId);
  }
}
