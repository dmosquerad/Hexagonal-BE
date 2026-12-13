package com.architecture.hexagonal.application.databuilder.model.command.idempotency;

import com.architecture.hexagonal.application.model.command.idempotency.ExecuteIdempotentSynchronousCommand;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequestSnapshot;
import java.util.UUID;
import java.util.function.Supplier;
import lombok.Builder;

@Builder
public class ExecuteIdempotentSynchronousCommandTestDataBuilder {

  @Builder.Default UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000001");

  @Builder.Default String requestFingerprint = "request-fingerprint";

  @Builder.Default
  IdempotencyRequestSnapshot requestSnapshot =
      new IdempotencyRequestSnapshot("POST", "/users", "{\"email\":\"test@example.com\"}");

  @Builder.Default Supplier<String> action = () -> "result";

  @Builder.Default Class<String> resultType = String.class;

  public ExecuteIdempotentSynchronousCommand<String> executeIdempotentSynchronousCommand() {
    return ExecuteIdempotentSynchronousCommand.<String>builder()
        .idempotencyId(idempotencyId)
        .requestFingerprint(requestFingerprint)
        .requestSnapshot(requestSnapshot)
        .action(action)
        .resultType(resultType)
        .build();
  }
}
