package com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.idempotency;

import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.dao.idempotency.IdempotencySynchronousRedisDataTestDataBuilder;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class IdempotencySynchronousRedisDataTest {

  @Test
  void compositeIdShouldIncludeRequestFieldsAndBodyHash() {
    final IdempotencySynchronousRedisData<String, String> redisDao =
        IdempotencySynchronousRedisDataTestDataBuilder.builder()
            .build()
            .idempotencySynchronousRedisData();

    Assertions.assertThat(redisDao.key().getRedisKey())
        .isEqualTo(
            "synchronous:idempotency:00000000-0000-0000-0000-000000000001:POST:/users:"
                + "7a6ef0592ce0cc29c774e97b4d73da62fc973968");
  }
}
