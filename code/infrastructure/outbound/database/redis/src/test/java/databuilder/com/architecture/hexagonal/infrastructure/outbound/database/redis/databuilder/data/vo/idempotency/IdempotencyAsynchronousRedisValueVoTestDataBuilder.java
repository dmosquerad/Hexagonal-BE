package com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.vo.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency.IdempotencyAsynchronousRedisValueVo;
import lombok.Builder;

@Builder
public class IdempotencyAsynchronousRedisValueVoTestDataBuilder {

  @Builder.Default private IdempotencyClaimStatus status = IdempotencyClaimStatus.PROCESSING;

  public IdempotencyAsynchronousRedisValueVo idempotencyAsynchronousRedisValueVo() {
    return IdempotencyAsynchronousRedisValueVo.builder().status(status).build();
  }
}
