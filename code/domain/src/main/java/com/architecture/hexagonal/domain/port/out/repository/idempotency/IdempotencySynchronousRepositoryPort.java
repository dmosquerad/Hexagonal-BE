package com.architecture.hexagonal.domain.port.out.repository.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import java.util.UUID;
import lombok.NonNull;

public interface IdempotencySynchronousRepositoryPort {

  IdempotencyClaimStatus claim(@NonNull UUID idempotencyId, @NonNull String requestFingerprint);

  <T> void complete(
      @NonNull UUID idempotencyId, @NonNull String requestFingerprint, @NonNull T result);

  <T> T getCompletedResult(
      @NonNull UUID idempotencyId,
      @NonNull String requestFingerprint,
      @NonNull Class<T> resultType);

  void release(@NonNull UUID idempotencyId, @NonNull String requestFingerprint);
}
