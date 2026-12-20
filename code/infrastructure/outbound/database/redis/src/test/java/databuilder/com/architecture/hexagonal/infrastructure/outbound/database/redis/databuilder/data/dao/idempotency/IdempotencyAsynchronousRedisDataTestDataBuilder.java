package com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.dao.idempotency;

import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.idempotency.IdempotencyAsynchronousRedisData;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency.IdempotencyAsynchronousRedisKeyVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency.IdempotencyAsynchronousRedisValueVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.vo.idempotency.IdempotencyAsynchronousRedisKeyVoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.vo.idempotency.IdempotencyAsynchronousRedisValueVoTestDataBuilder;
import lombok.Builder;

@Builder
public class IdempotencyAsynchronousRedisDataTestDataBuilder {

  @Builder.Default
  private IdempotencyAsynchronousRedisKeyVo key =
      IdempotencyAsynchronousRedisKeyVoTestDataBuilder.builder()
          .build()
          .idempotencyAsynchronousRedisKeyVo();

  @Builder.Default
  private IdempotencyAsynchronousRedisValueVo value =
      IdempotencyAsynchronousRedisValueVoTestDataBuilder.builder()
          .build()
          .idempotencyAsynchronousRedisValueVo();

  public IdempotencyAsynchronousRedisData idempotencyAsynchronousRedisData() {
    return IdempotencyAsynchronousRedisData.builder().key(key).value(value).build();
  }
}
