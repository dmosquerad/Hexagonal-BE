package com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.dao.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.idempotency.IdempotencySynchronousRedisData;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency.IdempotencySynchronousRedisKeyVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency.IdempotencySynchronousRedisValueVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.vo.idempotency.IdempotencySynchronousRedisKeyVoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.vo.idempotency.IdempotencySynchronousRedisValueVoTestDataBuilder;
import lombok.Builder;

@Builder
public class IdempotencySynchronousRedisDataTestDataBuilder {

  @Builder.Default
  private IdempotencySynchronousRedisKeyVo<String> key =
      IdempotencySynchronousRedisKeyVoTestDataBuilder.builder()
          .build()
          .idempotencySynchronousRedisKeyVo();

  @Builder.Default
  private IdempotencySynchronousRedisValueVo<String> value =
      IdempotencySynchronousRedisValueVoTestDataBuilder.<String>builder()
          .build()
          .idempotencySynchronousRedisValueVo();

  public IdempotencySynchronousRedisData<String, String> idempotencySynchronousRedisData() {
    return IdempotencySynchronousRedisData.<String, String>builder()
        .key(key)
        .value(value)
        .build();
  }
}
