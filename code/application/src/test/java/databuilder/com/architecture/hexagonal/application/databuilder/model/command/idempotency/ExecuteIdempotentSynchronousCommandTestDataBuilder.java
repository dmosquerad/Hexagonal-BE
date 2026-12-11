package com.architecture.hexagonal.application.databuilder.model.command.idempotency;

import com.architecture.hexagonal.application.model.command.idempotency.ExecuteIdempotentSynchronousCommand;
import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyRequestTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import java.util.function.Supplier;
import lombok.Builder;

@Builder
public class ExecuteIdempotentSynchronousCommandTestDataBuilder {

  @Builder.Default
  IdempotencyRequest<String> requestSnapshot =
      IdempotencyRequestTestDataBuilder.<String>builder()
          .body("test@example.com|Test User")
          .build()
          .idempotencyRequest();

  @Builder.Default Supplier<String> action = () -> "result";

  @Builder.Default Class<String> resultType = String.class;

  public ExecuteIdempotentSynchronousCommand<String, String> executeIdempotentSynchronousCommand() {
    return ExecuteIdempotentSynchronousCommand.<String, String>builder()
        .requestSnapshot(requestSnapshot)
        .action(action)
        .resultType(resultType)
        .build();
  }
}
