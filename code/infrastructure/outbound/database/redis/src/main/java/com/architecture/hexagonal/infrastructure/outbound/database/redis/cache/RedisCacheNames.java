package com.architecture.hexagonal.infrastructure.outbound.database.redis.cache;

import lombok.experimental.UtilityClass;

@UtilityClass
public class RedisCacheNames {

  public static final String OUTBOX_READ = "outboxRead";
  public static final String INBOX_READ = "inboxRead";
}
