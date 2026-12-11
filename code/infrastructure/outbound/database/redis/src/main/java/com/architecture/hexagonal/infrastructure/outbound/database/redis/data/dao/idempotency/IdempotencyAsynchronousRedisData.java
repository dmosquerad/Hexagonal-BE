package com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.idempotency;

import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency.IdempotencyAsynchronousRedisKeyVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency.IdempotencyAsynchronousRedisValueVo;
import java.io.Serial;
import java.io.Serializable;
import lombok.Builder;
import lombok.NonNull;

@Builder
public record IdempotencyAsynchronousRedisData(
    @NonNull IdempotencyAsynchronousRedisKeyVo key, IdempotencyAsynchronousRedisValueVo value)
    implements Serializable {

  @Serial private static final long serialVersionUID = 1L;
}
