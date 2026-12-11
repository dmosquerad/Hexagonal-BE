package com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency;

import com.architecture.hexagonal.infrastructure.outbound.database.redis.naming.RedisIdempotencyNames;
import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;
import lombok.Builder;
import lombok.NonNull;

@Builder
public record IdempotencyAsynchronousRedisKeyVo(@NonNull UUID idempotencyId)
    implements Serializable {

  @Serial private static final long serialVersionUID = 1L;

  public String getRedisKey() {
    return RedisIdempotencyNames.KEY_PREFIX_ASYNCHRONOUS + idempotencyId;
  }

  public String getRedisResultKey() {
    return getRedisKey() + RedisIdempotencyNames.KEY_SUFFIX_RESULT;
  }
}
