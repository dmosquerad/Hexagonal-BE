package com.architecture.hexagonal.infrastructure.outbound.database.redis.message;

import lombok.experimental.UtilityClass;

@UtilityClass
public class IdempotencyRedisLogMessage {

  public static final String UNABLE_TO_DESERIALIZE_IDEMPOTENCY_ENTRY_LOG_MESSAGE =
      "Unable to deserialize idempotency entry {}; treating it as absent";
  public static final String UNABLE_TO_SERIALIZE_IDEMPOTENCY_RESERVATION_LOG_MESSAGE =
      "Unable to serialize idempotency reservation {}; continuing without persistence";
  public static final String UNABLE_TO_SERIALIZE_COMPLETED_IDEMPOTENCY_ENTRY_LOG_MESSAGE =
      "Unable to serialize completed idempotency entry {}; skipping persistence";
}
