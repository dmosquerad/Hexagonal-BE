package com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.message.IdempotencyRedisMessage;
import lombok.Builder;
import lombok.NonNull;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

@Builder
public record IdempotencyAsynchronousRedisValueVo(@NonNull IdempotencyClaimStatus status) {

  private static final ObjectMapper OBJECT_MAPPER =
      JsonMapper.builder().findAndAddModules().build();

  public String serializeValue() {
    try {
      return OBJECT_MAPPER.writeValueAsString(this);
    } catch (final JacksonException e) {
      throw new IllegalStateException(
          IdempotencyRedisMessage.UNABLE_TO_SERIALIZE_IDEMPOTENCY_VALUE_MESSAGE, e);
    }
  }

  public static IdempotencyAsynchronousRedisValueVo deserializeValue(final String storedValue) {
    try {
      return OBJECT_MAPPER.readValue(storedValue, IdempotencyAsynchronousRedisValueVo.class);
    } catch (final JacksonException | IllegalArgumentException e) {
      throw new IllegalStateException(
          IdempotencyRedisMessage.UNABLE_TO_DESERIALIZE_IDEMPOTENCY_VALUE_MESSAGE, e);
    }
  }
}
