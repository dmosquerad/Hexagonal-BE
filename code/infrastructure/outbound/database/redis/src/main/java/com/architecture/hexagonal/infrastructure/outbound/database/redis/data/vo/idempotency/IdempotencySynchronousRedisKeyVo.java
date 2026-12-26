package com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency;

import java.util.UUID;
import lombok.Builder;
import lombok.NonNull;

@Builder
public record IdempotencySynchronousRedisKeyVo(
    @NonNull UUID idempotencyId, @NonNull String method, @NonNull String path) {

  public String getRedisKey() {
    return idempotencyId + ":" + method + ":" + path;
  }
}
