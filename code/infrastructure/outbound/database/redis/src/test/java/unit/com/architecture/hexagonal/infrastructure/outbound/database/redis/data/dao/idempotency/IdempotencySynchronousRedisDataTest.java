package com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.idempotency;

import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.dao.idempotency.IdempotencySynchronousRedisDataTestDataBuilder;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class IdempotencySynchronousRedisDataTest {

  @Test
  void compositeIdShouldIncludeRequestFieldsWithoutBody() {
    final IdempotencySynchronousRedisData<Object, String> redisDao =
        IdempotencySynchronousRedisDataTestDataBuilder.builder()
            .build()
            .idempotencySynchronousRedisData();

    Assertions.assertThat(redisDao.key().getRedisKey())
        .isEqualTo("00000000-0000-0000-0000-000000000001:POST:/users");
  }
}
