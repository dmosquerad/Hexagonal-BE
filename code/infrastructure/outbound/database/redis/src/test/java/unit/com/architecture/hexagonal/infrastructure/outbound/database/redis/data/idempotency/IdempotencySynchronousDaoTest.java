package com.architecture.hexagonal.infrastructure.outbound.database.redis.data.idempotency;

import static org.assertj.core.api.Assertions.assertThat;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.idempotency.IdempotencySynchronousDao.IdempotencySynchronousKeyDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.idempotency.IdempotencySynchronousDao.IdempotencySynchronousValueDao;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class IdempotencySynchronousDaoTest {

  @Test
  void hashBodyShouldUseSha256AndUtf8() {
    assertThat(IdempotencySynchronousDao.hashBody("\"caf\u00e9\""))
        .isEqualTo("28380feb8724d669bc8d4cf5b5a5bb1adbdc61b81ebd06f3fabc567b4f3b0fc5");
  }

  @Test
  void compositeIdShouldIncludeRequestFieldsAndBodyHash() {
    final IdempotencySynchronousDao<String, String> dao =
        IdempotencySynchronousDao.<String, String>builder()
            .key(
                new IdempotencySynchronousKeyDao<>(
                    UUID.fromString("00000000-0000-0000-0000-000000000001"),
                    "POST",
                    "/users",
                    "\"test@example.com|Test User\""))
            .value(new IdempotencySynchronousValueDao<>(IdempotencyClaimStatus.PROCESSING, null))
            .build();

    assertThat(dao.getRedisKey())
        .isEqualTo(
            "synchronous:idempotency:00000000-0000-0000-0000-000000000001:POST:/users:"
                + "131be0e50629076d24b6a9c12aea29ed13e9a71ed922b4935e51085599bfc214");
  }
}
