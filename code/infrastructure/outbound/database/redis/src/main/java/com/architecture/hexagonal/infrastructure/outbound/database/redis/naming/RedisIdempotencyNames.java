package com.architecture.hexagonal.infrastructure.outbound.database.redis.naming;

import lombok.experimental.UtilityClass;

@UtilityClass
public class RedisIdempotencyNames {

  public static final String KEY_PREFIX_ASYNCHRONOUS = "asynchronous:idempotency:";
  public static final String KEY_PREFIX_SYNCHRONOUS = "synchronous:idempotency:";
  public static final String KEY_SUFFIX_RESULT = ":result";
  public static final String KEY_SUFFIX_REQUEST = ":request";
}
