package com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.idempotency;

import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency.IdempotencySynchronousRedisKeyVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency.IdempotencySynchronousRedisValueVo;
import java.io.Serial;
import java.io.Serializable;
import lombok.Builder;
import lombok.NonNull;

@Builder
public record IdempotencySynchronousRedisData<B, T>(
    @NonNull IdempotencySynchronousRedisKeyVo key, IdempotencySynchronousRedisValueVo<B, T> value)
    implements Serializable {

  @Serial private static final long serialVersionUID = 1L;
}
