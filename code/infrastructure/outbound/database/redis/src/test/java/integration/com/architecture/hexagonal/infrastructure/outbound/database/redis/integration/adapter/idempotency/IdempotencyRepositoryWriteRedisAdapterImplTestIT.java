package com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.adapter.idempotency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.idempotency.IdempotencyRepositoryWriteRedisAdapterImpl;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisIT;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisTestApplication;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.naming.RedisIdempotencyNames;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;

@SpringBootTest(
    classes = {RedisTestApplication.class, IdempotencyRepositoryWriteRedisAdapterImpl.class})
class IdempotencyRepositoryWriteRedisAdapterImplTestIT extends RedisIT {

  @Autowired private IdempotencyRepositoryWriteRedisAdapterImpl redisAdapter;

  @Autowired private StringRedisTemplate stringRedisTemplate;

  @Autowired private RedisTemplate<String, Object> idempotencyResultRedisTemplate;

  @Test
  void claimShouldClaimNewIdempotencyKey() {
    final UUID idempotencyId = UUID.randomUUID();

    assertThat(redisAdapter.claim(idempotencyId)).isEqualTo(IdempotencyClaimStatus.CLAIMED);
    assertThat(stringRedisTemplate.opsForValue().get(key(idempotencyId)))
        .isEqualTo(IdempotencyClaimStatus.PROCESSING.name());
  }

  @Test
  void claimShouldReturnProcessingForExistingProcessingStatus() {
    final UUID idempotencyId = UUID.randomUUID();
    stringRedisTemplate
        .opsForValue()
        .set(key(idempotencyId), IdempotencyClaimStatus.PROCESSING.name());

    assertThat(redisAdapter.claim(idempotencyId)).isEqualTo(IdempotencyClaimStatus.PROCESSING);
  }

  @Test
  void claimShouldReturnCompletedForExistingCompletedStatus() {
    final UUID idempotencyId = UUID.randomUUID();
    stringRedisTemplate
        .opsForValue()
        .set(key(idempotencyId), IdempotencyClaimStatus.COMPLETED.name());

    assertThat(redisAdapter.claim(idempotencyId)).isEqualTo(IdempotencyClaimStatus.COMPLETED);
  }

  @Test
  void claimShouldRejectUnknownStatus() {
    final UUID idempotencyId = UUID.randomUUID();
    stringRedisTemplate.opsForValue().set(key(idempotencyId), "UNKNOWN");

    assertThatThrownBy(() -> redisAdapter.claim(idempotencyId))
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void completeWithoutResultShouldDeleteOldResultAndMarkKeyCompleted() {
    final UUID idempotencyId = UUID.randomUUID();
    idempotencyResultRedisTemplate.opsForValue().set(resultKey(idempotencyId), "stale");

    redisAdapter.complete(idempotencyId);

    assertThat(stringRedisTemplate.opsForValue().get(key(idempotencyId)))
        .isEqualTo(IdempotencyClaimStatus.COMPLETED.name());
    assertThat(idempotencyResultRedisTemplate.opsForValue().get(resultKey(idempotencyId)))
        .isNull();
  }

  @Test
  void completeWithResultShouldStoreAndReturnResult() {
    final UUID idempotencyId = UUID.randomUUID();
    final String result = "stored-result";

    redisAdapter.complete(idempotencyId, result);

    assertThat(redisAdapter.getCompletedResult(idempotencyId, String.class)).isEqualTo(result);
    assertThat(stringRedisTemplate.opsForValue().get(key(idempotencyId)))
        .isEqualTo(IdempotencyClaimStatus.COMPLETED.name());
  }

  @Test
  void getCompletedResultShouldFailWhenNoResultWasStored() {
    assertThatThrownBy(() -> redisAdapter.getCompletedResult(UUID.randomUUID(), String.class))
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void releaseShouldDeleteStatusAndResultKeys() {
    final UUID idempotencyId = UUID.randomUUID();
    redisAdapter.complete(idempotencyId, "stored-result");

    redisAdapter.release(idempotencyId);

    assertThat(stringRedisTemplate.hasKey(key(idempotencyId))).isFalse();
    assertThat(idempotencyResultRedisTemplate.hasKey(resultKey(idempotencyId))).isFalse();
  }

  private String key(final UUID idempotencyId) {
    return RedisIdempotencyNames.KEY_PREFIX_ASYNCHRONOUS + idempotencyId;
  }

  private String resultKey(final UUID idempotencyId) {
    return key(idempotencyId) + RedisIdempotencyNames.KEY_SUFFIX_RESULT;
  }
}
