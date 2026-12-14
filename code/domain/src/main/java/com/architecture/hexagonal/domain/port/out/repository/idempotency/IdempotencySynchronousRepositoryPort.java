package com.architecture.hexagonal.domain.port.out.repository.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import java.util.UUID;
import lombok.NonNull;

public interface IdempotencySynchronousRepositoryPort {

  IdempotencyClaimStatus claim(
      @NonNull UUID idempotencyId, @NonNull IdempotencyRequest requestSnapshot);

  void saveRequestSnapshot(
      @NonNull UUID idempotencyId, @NonNull IdempotencyRequest requestSnapshot);

  <T> void complete(
      @NonNull UUID idempotencyId, @NonNull IdempotencyRequest requestSnapshot, @NonNull T result);

  <T> T getCompletedResult(
      @NonNull UUID idempotencyId,
      @NonNull IdempotencyRequest requestSnapshot,
      @NonNull Class<T> resultType);

  void release(@NonNull UUID idempotencyId, @NonNull IdempotencyRequest requestSnapshot);
}
