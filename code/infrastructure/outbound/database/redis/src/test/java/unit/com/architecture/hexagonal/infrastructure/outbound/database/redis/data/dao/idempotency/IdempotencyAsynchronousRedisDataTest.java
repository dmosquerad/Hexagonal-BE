package com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency.IdempotencyAsynchronousRedisValueVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.dao.idempotency.IdempotencyAsynchronousRedisDataTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.vo.idempotency.IdempotencyAsynchronousRedisKeyVoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.vo.idempotency.IdempotencyAsynchronousRedisValueVoTestDataBuilder;
import java.util.Arrays;
import java.util.List;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class IdempotencyAsynchronousRedisDataTest {

  @Test
  void buildsRedisKeyAndStatusValue() {
    final IdempotencyAsynchronousRedisData redisDao =
        IdempotencyAsynchronousRedisDataTestDataBuilder.builder()
            .build()
            .idempotencyAsynchronousRedisData();

    Assertions.assertThat(
            List.of(
                redisDao.key(),
                redisDao.value(),
                redisDao.key().getRedisKey(),
                redisDao.value().serializeValue()))
        .containsExactly(
            IdempotencyAsynchronousRedisKeyVoTestDataBuilder.builder()
                .build()
                .idempotencyAsynchronousRedisKeyVo(),
            IdempotencyAsynchronousRedisValueVoTestDataBuilder.builder()
                .status(IdempotencyClaimStatus.PROCESSING)
                .build()
                .idempotencyAsynchronousRedisValueVo(),
            "00000000-0000-0000-0000-000000000001",
            "{\"status\":\"PROCESSING\"}");
  }

  @Test
  void deserializesStoredJsonStatuses() {
    Assertions.assertThat(
            List.of(
                IdempotencyAsynchronousRedisValueVo.deserializeValue("{\"status\":\"PROCESSING\"}"),
                IdempotencyAsynchronousRedisValueVo.deserializeValue("{\"status\":\"COMPLETED\"}")))
        .containsExactly(
            IdempotencyAsynchronousRedisValueVoTestDataBuilder.builder()
                .status(IdempotencyClaimStatus.PROCESSING)
                .build()
                .idempotencyAsynchronousRedisValueVo(),
            IdempotencyAsynchronousRedisValueVoTestDataBuilder.builder()
                .status(IdempotencyClaimStatus.COMPLETED)
                .build()
                .idempotencyAsynchronousRedisValueVo());
  }

  @Test
  void rejectsInvalidStoredStatuses() {
    final List<String> storedValues =
        Arrays.asList(
            "PROCESSING",
            "UNKNOWN",
            "COMPLETED:legacy:fingerprint",
            "{\"status\":\"UNKNOWN\"}",
            "{\"status\":\"ERROR\"}",
            "{\"status\":null}",
            "{\"status\":",
            "{}",
            null);
    for (final String storedValue : storedValues) {
      Assertions.assertThatThrownBy(
              () -> IdempotencyAsynchronousRedisValueVo.deserializeValue(storedValue))
          .isInstanceOf(IllegalStateException.class)
          .hasMessageContaining("Unable to deserialize idempotency value");
    }
  }
}
