package com.architecture.hexagonal.application.databuilder.model.command.idempotency;

import com.architecture.hexagonal.application.model.command.idempotency.ExecuteIdempotentSynchronousCommand;
import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyRequestTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import java.util.UUID;
import java.util.function.Supplier;
import lombok.Builder;

@Builder
public class ExecuteIdempotentSynchronousCommandTestDataBuilder {

  @Builder.Default UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000001");

  @Builder.Default
  IdempotencyRequest requestSnapshot =
      IdempotencyRequestTestDataBuilder.builder().build().idempotencyRequest();

  @Builder.Default Supplier<String> action = () -> "result";

  @Builder.Default Class<String> resultType = String.class;

  public ExecuteIdempotentSynchronousCommand<String> executeIdempotentSynchronousCommand() {
    return ExecuteIdempotentSynchronousCommand.<String>builder()
        .idempotencyId(idempotencyId)
        .requestSnapshot(requestSnapshot)
        .action(action)
        .resultType(resultType)
        .build();
  }
}
