package com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import lombok.Builder;
import lombok.NonNull;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

@Builder
public record IdempotencySynchronousRedisValueVo<T>(
    @NonNull IdempotencyClaimStatus status, T result) {

  private static final ObjectMapper OBJECT_MAPPER =
      JsonMapper.builder().findAndAddModules().build();

  public String serializeValue() {
    try {
      return OBJECT_MAPPER.writeValueAsString(this);
    } catch (final JacksonException _) {
      return "{}";
    }
  }

  public static <T> IdempotencySynchronousRedisValueVo<T> deserializeValue(
      final String stored, final Class<T> resultType) {
    try {
      return OBJECT_MAPPER.readValue(
          stored,
          OBJECT_MAPPER
              .getTypeFactory()
              .constructParametricType(IdempotencySynchronousRedisValueVo.class, resultType));
    } catch (final Exception _) {
      return IdempotencySynchronousRedisValueVo.<T>builder()
          .status(IdempotencyClaimStatus.ERROR)
          .build();
    }
  }
}
