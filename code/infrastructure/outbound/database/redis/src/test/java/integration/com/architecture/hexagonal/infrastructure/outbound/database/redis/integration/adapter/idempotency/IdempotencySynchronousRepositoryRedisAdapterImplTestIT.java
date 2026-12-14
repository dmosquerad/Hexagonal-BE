package com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.adapter.idempotency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyRequestTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.idempotency.IdempotencySynchronousRepositoryRedisAdapterImpl;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisIT;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisTestApplication;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.naming.RedisIdempotencyNames;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;

@SpringBootTest(
    classes = {RedisTestApplication.class, IdempotencySynchronousRepositoryRedisAdapterImpl.class})
class IdempotencySynchronousRepositoryRedisAdapterImplTestIT extends RedisIT {

  private static final IdempotencyRequest REQUEST_SNAPSHOT =
      IdempotencyRequestTestDataBuilder.builder().build().idempotencyRequest();
  private static final IdempotencyRequest OTHER_REQUEST_SNAPSHOT =
      IdempotencyRequestTestDataBuilder.builder()
          .email("other@example.com")
          .build()
          .idempotencyRequest();

  @Autowired private IdempotencySynchronousRepositoryRedisAdapterImpl redisAdapter;

  @Autowired private StringRedisTemplate stringRedisTemplate;

  @Autowired private RedisTemplate<String, Object> idempotencyResultRedisTemplate;

  @Test
  void claimShouldPersistRequestSnapshotAndReturnClaimed() {
    final UUID idempotencyId = UUID.randomUUID();

    assertThat(redisAdapter.claim(idempotencyId, REQUEST_SNAPSHOT))
        .isEqualTo(IdempotencyClaimStatus.CLAIMED);
    redisAdapter.saveRequestSnapshot(idempotencyId, REQUEST_SNAPSHOT);
    assertThat(stringRedisTemplate.opsForValue().get(key(idempotencyId, REQUEST_SNAPSHOT)))
        .isEqualTo(IdempotencyClaimStatus.PROCESSING.name());
    assertThat(
            idempotencyResultRedisTemplate
                .opsForValue()
                .get(requestKey(idempotencyId, REQUEST_SNAPSHOT)))
        .isEqualTo(REQUEST_SNAPSHOT);
    assertThat(
            stringRedisTemplate
                .opsForValue()
                .get(requestKey(idempotencyId, REQUEST_SNAPSHOT)))
        .contains("POST", "/users", "test@example.com");
    assertThat(
            idempotencyResultRedisTemplate.getExpire(
                requestKey(idempotencyId, REQUEST_SNAPSHOT), TimeUnit.SECONDS))
        .isBetween(1L, TimeUnit.HOURS.toSeconds(24));
  }

  @Test
  void claimShouldReturnProcessingForMatchingRequest() {
    final UUID idempotencyId = UUID.randomUUID();
    stringRedisTemplate
        .opsForValue()
        .set(key(idempotencyId, REQUEST_SNAPSHOT), IdempotencyClaimStatus.PROCESSING.name());

    assertThat(redisAdapter.claim(idempotencyId, REQUEST_SNAPSHOT))
        .isEqualTo(IdempotencyClaimStatus.PROCESSING);
  }

  @Test
  void claimShouldReplayMatchingLegacyEntry() {
    final UUID idempotencyId = UUID.randomUUID();
    final String legacyKey = RedisIdempotencyNames.KEY_PREFIX_ASYNCHRONOUS + idempotencyId;
    stringRedisTemplate
        .opsForValue()
        .set(
            legacyKey,
            IdempotencyClaimStatus.COMPLETED.name() + ":" + REQUEST_SNAPSHOT.fingerprint());
    idempotencyResultRedisTemplate
        .opsForValue()
        .set(legacyKey + RedisIdempotencyNames.KEY_SUFFIX_RESULT, "legacy-result");

    assertThat(redisAdapter.claim(idempotencyId, REQUEST_SNAPSHOT))
        .isEqualTo(IdempotencyClaimStatus.COMPLETED);
    assertThat(redisAdapter.getCompletedResult(idempotencyId, REQUEST_SNAPSHOT, String.class))
        .isEqualTo("legacy-result");
  }

  @Test
  void claimShouldStoreDistinctRequestsUnderCompositeKeys() {
    final UUID idempotencyId = UUID.randomUUID();
    assertThat(redisAdapter.claim(idempotencyId, REQUEST_SNAPSHOT))
        .isEqualTo(IdempotencyClaimStatus.CLAIMED);
    redisAdapter.saveRequestSnapshot(idempotencyId, REQUEST_SNAPSHOT);
    redisAdapter.complete(idempotencyId, REQUEST_SNAPSHOT, "first-result");

    assertThat(redisAdapter.claim(idempotencyId, OTHER_REQUEST_SNAPSHOT))
        .isEqualTo(IdempotencyClaimStatus.CLAIMED);
    redisAdapter.saveRequestSnapshot(idempotencyId, OTHER_REQUEST_SNAPSHOT);
    assertThat(stringRedisTemplate.opsForValue().get(key(idempotencyId, REQUEST_SNAPSHOT)))
        .isEqualTo(IdempotencyClaimStatus.COMPLETED.name());
    assertThat(
            idempotencyResultRedisTemplate
                .opsForValue()
                .get(resultKey(idempotencyId, REQUEST_SNAPSHOT)))
        .isEqualTo("first-result");
    assertThat(stringRedisTemplate.opsForValue().get(key(idempotencyId, OTHER_REQUEST_SNAPSHOT)))
        .isEqualTo(IdempotencyClaimStatus.PROCESSING.name());
    assertThat(
            idempotencyResultRedisTemplate
                .opsForValue()
                .get(requestKey(idempotencyId, REQUEST_SNAPSHOT)))
        .isEqualTo(REQUEST_SNAPSHOT);
    assertThat(
            idempotencyResultRedisTemplate
                .opsForValue()
                .get(requestKey(idempotencyId, OTHER_REQUEST_SNAPSHOT)))
        .isEqualTo(OTHER_REQUEST_SNAPSHOT);

    redisAdapter.complete(idempotencyId, OTHER_REQUEST_SNAPSHOT, "second-result");

    assertThat(redisAdapter.claim(idempotencyId, REQUEST_SNAPSHOT))
        .isEqualTo(IdempotencyClaimStatus.COMPLETED);
    assertThat(redisAdapter.claim(idempotencyId, OTHER_REQUEST_SNAPSHOT))
        .isEqualTo(IdempotencyClaimStatus.COMPLETED);
    assertThat(
            redisAdapter.getCompletedResult(idempotencyId, REQUEST_SNAPSHOT, String.class))
        .isEqualTo("first-result");
    assertThat(
            redisAdapter.getCompletedResult(idempotencyId, OTHER_REQUEST_SNAPSHOT, String.class))
        .isEqualTo("second-result");
  }

  @Test
  void claimShouldRejectUnknownStatus() {
    final UUID idempotencyId = UUID.randomUUID();
    stringRedisTemplate.opsForValue().set(key(idempotencyId, REQUEST_SNAPSHOT), "UNKNOWN");

    assertThatThrownBy(() -> redisAdapter.claim(idempotencyId, REQUEST_SNAPSHOT))
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void completeShouldStoreAndReturnResult() {
    final UUID idempotencyId = UUID.randomUUID();
    final String result = "stored-result";

    redisAdapter.claim(idempotencyId, REQUEST_SNAPSHOT);
    redisAdapter.complete(idempotencyId, REQUEST_SNAPSHOT, result);

    assertThat(redisAdapter.getCompletedResult(idempotencyId, REQUEST_SNAPSHOT, String.class))
        .isEqualTo(result);
    assertThat(stringRedisTemplate.opsForValue().get(key(idempotencyId, REQUEST_SNAPSHOT)))
        .isEqualTo(IdempotencyClaimStatus.COMPLETED.name());
  }

  @Test
  void getCompletedResultShouldFailWhenNoResultWasStored() {
    assertThatThrownBy(
            () ->
                redisAdapter.getCompletedResult(
                    UUID.randomUUID(), REQUEST_SNAPSHOT, String.class))
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void releaseShouldDeleteStatusAndResultKeys() {
    final UUID idempotencyId = UUID.randomUUID();
    redisAdapter.claim(idempotencyId, REQUEST_SNAPSHOT);
    redisAdapter.saveRequestSnapshot(idempotencyId, REQUEST_SNAPSHOT);
    redisAdapter.complete(idempotencyId, REQUEST_SNAPSHOT, "stored-result");

    redisAdapter.release(idempotencyId, REQUEST_SNAPSHOT);

    assertThat(stringRedisTemplate.hasKey(key(idempotencyId, REQUEST_SNAPSHOT))).isFalse();
    assertThat(
            idempotencyResultRedisTemplate.hasKey(
                resultKey(idempotencyId, REQUEST_SNAPSHOT)))
        .isFalse();
    assertThat(
            idempotencyResultRedisTemplate.hasKey(
                requestKey(idempotencyId, REQUEST_SNAPSHOT)))
        .isFalse();
  }

  private String key(final UUID idempotencyId, final IdempotencyRequest requestSnapshot) {
    return RedisIdempotencyNames.KEY_PREFIX_SYNCHRONOUS
        + idempotencyId
        + ":"
        + requestSnapshot.fingerprint();
  }

  private String resultKey(final UUID idempotencyId, final IdempotencyRequest requestSnapshot) {
    return key(idempotencyId, requestSnapshot) + RedisIdempotencyNames.KEY_SUFFIX_RESULT;
  }

  private String requestKey(final UUID idempotencyId, final IdempotencyRequest requestSnapshot) {
    return key(idempotencyId, requestSnapshot) + RedisIdempotencyNames.KEY_SUFFIX_REQUEST;
  }
}
