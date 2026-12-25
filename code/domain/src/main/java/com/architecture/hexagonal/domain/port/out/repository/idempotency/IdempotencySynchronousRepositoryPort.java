package com.architecture.hexagonal.domain.port.out.repository.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyResult;
import java.util.Optional;
import lombok.NonNull;

public interface IdempotencySynchronousRepositoryPort {

  <T> Optional<IdempotencyResult<T>> find(
      @NonNull IdempotencyRequest<?> requestSnapshot, @NonNull Class<T> resultType);

  boolean reserve(@NonNull IdempotencyRequest<?> requestSnapshot);

  <T> void save(@NonNull IdempotencyRequest<?> requestSnapshot, @NonNull T result);

  void delete(@NonNull IdempotencyRequest<?> requestSnapshot);
}
