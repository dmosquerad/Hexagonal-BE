package com.architecture.hexagonal.application.model.command.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import java.util.Objects;
import java.util.function.Supplier;
import lombok.Builder;

@Builder
public record ExecuteIdempotentSynchronousCommand<B, T>(
    IdempotencyRequest<B> requestSnapshot, Supplier<T> action, Class<T> resultType) {

  public ExecuteIdempotentSynchronousCommand {
    if (!Objects.nonNull(requestSnapshot)) {
      throw new IllegalArgumentException("requestSnapshot must not be null");
    }
    if (!Objects.nonNull(action)) {
      throw new IllegalArgumentException("action must not be null");
    }
    if (!Objects.nonNull(resultType)) {
      throw new IllegalArgumentException("resultType must not be null");
    }
  }
}
