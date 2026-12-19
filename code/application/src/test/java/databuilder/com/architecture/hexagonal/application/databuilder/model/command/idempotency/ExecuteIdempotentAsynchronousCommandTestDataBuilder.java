package com.architecture.hexagonal.application.databuilder.model.command.idempotency;

import com.architecture.hexagonal.application.model.command.idempotency.ExecuteIdempotentAsynchronousCommand;
import java.util.UUID;
import lombok.Builder;

@Builder
public class ExecuteIdempotentAsynchronousCommandTestDataBuilder {

  @Builder.Default UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000001");

  @Builder.Default Runnable action = () -> {};

  public ExecuteIdempotentAsynchronousCommand executeIdempotentAsynchronousCommand() {
    return ExecuteIdempotentAsynchronousCommand.builder()
        .idempotencyId(idempotencyId)
        .action(action)
        .build();
  }
}
