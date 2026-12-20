package com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency;

import com.architecture.hexagonal.infrastructure.outbound.database.redis.naming.RedisIdempotencyNames;
import java.util.UUID;
import lombok.Builder;
import lombok.NonNull;
import org.springframework.data.redis.core.script.DigestUtils;

@Builder
public record IdempotencySynchronousRedisKeyVo<B>(
    @NonNull UUID idempotencyId, @NonNull String method, @NonNull String path, B body) {

  public String getRedisKey() {
    return RedisIdempotencyNames.KEY_PREFIX_SYNCHRONOUS
        + idempotencyId
        + ":"
        + method
        + ":"
        + path
        + ":"
        + DigestUtils.sha1DigestAsHex(body.toString());
  }
}
