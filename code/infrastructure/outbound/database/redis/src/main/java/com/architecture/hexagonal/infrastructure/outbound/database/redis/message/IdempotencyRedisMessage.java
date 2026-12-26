package com.architecture.hexagonal.infrastructure.outbound.database.redis.message;

import lombok.experimental.UtilityClass;

@UtilityClass
public class IdempotencyRedisMessage {

  public static final String UNABLE_TO_SERIALIZE_IDEMPOTENCY_VALUE_MESSAGE =
      "Unable to serialize idempotency value";
  public static final String UNABLE_TO_DESERIALIZE_IDEMPOTENCY_VALUE_MESSAGE =
      "Unable to deserialize idempotency value";
}
