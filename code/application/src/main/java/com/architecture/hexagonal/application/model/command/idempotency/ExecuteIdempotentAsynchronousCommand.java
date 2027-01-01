package com.architecture.hexagonal.application.model.command.idempotency;

import java.util.Objects;
import java.util.UUID;
import lombok.Builder;

@Builder
public record ExecuteIdempotentAsynchronousCommand(UUID idempotencyId, Runnable action) {

  public ExecuteIdempotentAsynchronousCommand {
    if (!Objects.nonNull(idempotencyId)) {
      throw new IllegalArgumentException("idempotencyId must not be null");
    }
    if (!Objects.nonNull(action)) {
      throw new IllegalArgumentException("action must not be null");
    }
  }
}
