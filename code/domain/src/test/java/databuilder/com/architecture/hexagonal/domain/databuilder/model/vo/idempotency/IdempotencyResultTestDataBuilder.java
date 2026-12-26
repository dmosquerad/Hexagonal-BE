package com.architecture.hexagonal.domain.databuilder.model.vo.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyResult;
import java.util.UUID;
import lombok.Builder;

@Builder
public class IdempotencyResultTestDataBuilder<T> {

  @Builder.Default
  private UUID idempotencyKey = UUID.fromString("00000000-0000-0000-0000-000000000001");

  @Builder.Default
  private IdempotencyResultValueTestDataBuilder<T> value =
      IdempotencyResultValueTestDataBuilder.<T>builder().build();

  public IdempotencyResult<T> idempotencyResult() {
    return IdempotencyResult.<T>builder()
        .idempotencyKey(idempotencyKey)
        .value(value.idempotencyResultValue())
        .build();
  }
}
