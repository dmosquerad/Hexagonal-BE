package com.architecture.hexagonal.domain.port.out.repository.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import java.util.Optional;
import lombok.NonNull;

public interface IdempotencySynchronousRepositoryPort {

  <T> IdempotencyClaimStatus claim(
      @NonNull IdempotencyRequest<?> requestSnapshot, @NonNull Class<T> resultType);

  <T> void complete(@NonNull IdempotencyRequest<?> requestSnapshot, @NonNull T result);

  <T> Optional<T> getCompletedResult(
      @NonNull IdempotencyRequest<?> requestSnapshot, @NonNull Class<T> resultType);

  void release(@NonNull IdempotencyRequest<?> requestSnapshot);
}
