package com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.vo.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency.IdempotencySynchronousRedisValueVo;
import lombok.Builder;

@Builder
public class IdempotencySynchronousRedisValueVoTestDataBuilder<T> {

  @Builder.Default private IdempotencyClaimStatus status = IdempotencyClaimStatus.PROCESSING;
  @Builder.Default
  private Object body = "test@example.com|Test User";
  @Builder.Default private T result = null;

  public IdempotencySynchronousRedisValueVo<Object, T> idempotencySynchronousRedisValueVo() {
    return IdempotencySynchronousRedisValueVo.of(status, body, result);
  }
}
