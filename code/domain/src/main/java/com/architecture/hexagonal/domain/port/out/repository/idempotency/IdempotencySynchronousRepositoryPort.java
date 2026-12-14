package com.architecture.hexagonal.domain.port.out.repository.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import lombok.NonNull;

public interface IdempotencySynchronousRepositoryPort {

  IdempotencyClaimStatus claim(@NonNull IdempotencyRequest requestSnapshot);

  void saveRequestSnapshot(@NonNull IdempotencyRequest requestSnapshot);

  <T> void complete(@NonNull IdempotencyRequest requestSnapshot, @NonNull T result);

  <T> T getCompletedResult(
      @NonNull IdempotencyRequest requestSnapshot, @NonNull Class<T> resultType);

  void release(@NonNull IdempotencyRequest requestSnapshot);
}
