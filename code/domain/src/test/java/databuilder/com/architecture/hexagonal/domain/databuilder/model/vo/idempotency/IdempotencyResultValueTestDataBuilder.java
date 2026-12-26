package com.architecture.hexagonal.domain.databuilder.model.vo.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyResultValue;
import java.util.Optional;
import lombok.Builder;

@Builder
public class IdempotencyResultValueTestDataBuilder<T> {

  @Builder.Default private IdempotencyClaimStatus status = IdempotencyClaimStatus.PROCESSING;

  @Builder.Default private Optional<T> result = Optional.empty();

  public IdempotencyResultValue<T> idempotencyResultValue() {
    return IdempotencyResultValue.<T>builder().status(status).result(result).build();
  }
}
