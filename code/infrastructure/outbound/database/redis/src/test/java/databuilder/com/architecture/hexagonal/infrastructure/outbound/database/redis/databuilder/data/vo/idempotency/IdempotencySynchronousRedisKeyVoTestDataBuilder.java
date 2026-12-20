package com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.vo.idempotency;

import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency.IdempotencySynchronousRedisKeyVo;
import java.util.UUID;
import lombok.Builder;

@Builder
public class IdempotencySynchronousRedisKeyVoTestDataBuilder {

  @Builder.Default
  private UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000001");

  @Builder.Default private String method = "POST";
  @Builder.Default private String path = "/users";
  @Builder.Default private String body = "\"test@example.com|Test User\"";

  public IdempotencySynchronousRedisKeyVo<String> idempotencySynchronousRedisKeyVo() {
    return IdempotencySynchronousRedisKeyVo.<String>builder()
        .idempotencyId(idempotencyId)
        .method(method)
        .path(path)
        .body(body)
        .build();
  }
}
