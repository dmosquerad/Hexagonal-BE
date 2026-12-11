package com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.vo.idempotency;

import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency.IdempotencyAsynchronousRedisKeyVo;
import java.util.UUID;
import lombok.Builder;

@Builder
public class IdempotencyAsynchronousRedisKeyVoTestDataBuilder {

  @Builder.Default
  private UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000001");

  public IdempotencyAsynchronousRedisKeyVo idempotencyAsynchronousRedisKeyVo() {
    return IdempotencyAsynchronousRedisKeyVo.builder().idempotencyId(idempotencyId).build();
  }
}
