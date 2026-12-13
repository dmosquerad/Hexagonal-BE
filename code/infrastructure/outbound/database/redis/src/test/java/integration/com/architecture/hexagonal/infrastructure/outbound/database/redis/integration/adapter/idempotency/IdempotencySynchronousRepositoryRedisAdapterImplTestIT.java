package com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.adapter.idempotency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequestSnapshot;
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

  private static final String REQUEST_FINGERPRINT = "request-fingerprint";
  private static final String OTHER_REQUEST_FINGERPRINT = "other-request-fingerprint";
  private static final IdempotencyRequestSnapshot REQUEST_SNAPSHOT =
      new IdempotencyRequestSnapshot("POST", "/users", "{\"email\":\"test@example.com\"}");

  @Autowired private IdempotencySynchronousRepositoryRedisAdapterImpl redisAdapter;

  @Autowired private StringRedisTemplate stringRedisTemplate;

  @Autowired private RedisTemplate<String, Object> idempotencyResultRedisTemplate;

  @Test
  void claimShouldPersistFingerprintAndReturnClaimed() {
    final UUID idempotencyId = UUID.randomUUID();

    assertThat(redisAdapter.claim(idempotencyId, REQUEST_FINGERPRINT))
        .isEqualTo(IdempotencyClaimStatus.CLAIMED);
    redisAdapter.saveRequestSnapshot(idempotencyId, REQUEST_FINGERPRINT, REQUEST_SNAPSHOT);
    assertThat(stringRedisTemplate.opsForValue().get(key(idempotencyId, REQUEST_FINGERPRINT)))
        .isEqualTo(IdempotencyClaimStatus.PROCESSING.name());
    assertThat(idempotencyResultRedisTemplate.opsForValue().get(requestKey(idempotencyId, REQUEST_FINGERPRINT)))
        .isEqualTo(REQUEST_SNAPSHOT);
    assertThat(
            idempotencyResultRedisTemplate.getExpire(
                requestKey(idempotencyId, REQUEST_FINGERPRINT), TimeUnit.SECONDS))
        .isBetween(1L, TimeUnit.HOURS.toSeconds(24));
  }

  @Test
  void claimShouldReturnProcessingForMatchingFingerprint() {
    final UUID idempotencyId = UUID.randomUUID();
    stringRedisTemplate
        .opsForValue()
        .set(key(idempotencyId, REQUEST_FINGERPRINT), IdempotencyClaimStatus.PROCESSING.name());

    assertThat(redisAdapter.claim(idempotencyId, REQUEST_FINGERPRINT))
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
            IdempotencyClaimStatus.COMPLETED.name() + ":" + REQUEST_FINGERPRINT);
    idempotencyResultRedisTemplate
        .opsForValue()
        .set(legacyKey + RedisIdempotencyNames.KEY_SUFFIX_RESULT, "legacy-result");

    assertThat(redisAdapter.claim(idempotencyId, REQUEST_FINGERPRINT))
        .isEqualTo(IdempotencyClaimStatus.COMPLETED);
    assertThat(redisAdapter.getCompletedResult(idempotencyId, REQUEST_FINGERPRINT, String.class))
        .isEqualTo("legacy-result");
  }

  @Test
  void claimShouldStoreDistinctRequestsUnderCompositeKeys() {
    final UUID idempotencyId = UUID.randomUUID();
    assertThat(redisAdapter.claim(idempotencyId, REQUEST_FINGERPRINT))
        .isEqualTo(IdempotencyClaimStatus.CLAIMED);
    redisAdapter.complete(idempotencyId, REQUEST_FINGERPRINT, "first-result");

    assertThat(redisAdapter.claim(idempotencyId, OTHER_REQUEST_FINGERPRINT))
        .isEqualTo(IdempotencyClaimStatus.CLAIMED);
    assertThat(stringRedisTemplate.opsForValue().get(key(idempotencyId, REQUEST_FINGERPRINT)))
        .isEqualTo(IdempotencyClaimStatus.COMPLETED.name());
    assertThat(
            idempotencyResultRedisTemplate
                .opsForValue()
                .get(resultKey(idempotencyId, REQUEST_FINGERPRINT)))
        .isEqualTo("first-result");
    assertThat(stringRedisTemplate.opsForValue().get(key(idempotencyId, OTHER_REQUEST_FINGERPRINT)))
        .isEqualTo(IdempotencyClaimStatus.PROCESSING.name());

    redisAdapter.complete(idempotencyId, OTHER_REQUEST_FINGERPRINT, "second-result");

    assertThat(redisAdapter.claim(idempotencyId, REQUEST_FINGERPRINT))
        .isEqualTo(IdempotencyClaimStatus.COMPLETED);
    assertThat(redisAdapter.claim(idempotencyId, OTHER_REQUEST_FINGERPRINT))
        .isEqualTo(IdempotencyClaimStatus.COMPLETED);
    assertThat(
            redisAdapter.getCompletedResult(idempotencyId, REQUEST_FINGERPRINT, String.class))
        .isEqualTo("first-result");
    assertThat(
            redisAdapter.getCompletedResult(idempotencyId, OTHER_REQUEST_FINGERPRINT, String.class))
        .isEqualTo("second-result");
  }

  @Test
  void claimShouldRejectUnknownStatus() {
    final UUID idempotencyId = UUID.randomUUID();
    stringRedisTemplate.opsForValue().set(key(idempotencyId, REQUEST_FINGERPRINT), "UNKNOWN");

    assertThatThrownBy(() -> redisAdapter.claim(idempotencyId, REQUEST_FINGERPRINT))
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void completeShouldStoreAndReturnResult() {
    final UUID idempotencyId = UUID.randomUUID();
    final String result = "stored-result";

    redisAdapter.claim(idempotencyId, REQUEST_FINGERPRINT);
    redisAdapter.complete(idempotencyId, REQUEST_FINGERPRINT, result);

    assertThat(redisAdapter.getCompletedResult(idempotencyId, REQUEST_FINGERPRINT, String.class))
        .isEqualTo(result);
    assertThat(stringRedisTemplate.opsForValue().get(key(idempotencyId, REQUEST_FINGERPRINT)))
        .isEqualTo(IdempotencyClaimStatus.COMPLETED.name());
  }

  @Test
  void getCompletedResultShouldFailWhenNoResultWasStored() {
    assertThatThrownBy(
            () ->
                redisAdapter.getCompletedResult(
                    UUID.randomUUID(), REQUEST_FINGERPRINT, String.class))
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void releaseShouldDeleteStatusAndResultKeys() {
    final UUID idempotencyId = UUID.randomUUID();
    redisAdapter.claim(idempotencyId, REQUEST_FINGERPRINT);
    redisAdapter.saveRequestSnapshot(idempotencyId, REQUEST_FINGERPRINT, REQUEST_SNAPSHOT);
    redisAdapter.complete(idempotencyId, REQUEST_FINGERPRINT, "stored-result");

    redisAdapter.release(idempotencyId, REQUEST_FINGERPRINT);

    assertThat(stringRedisTemplate.hasKey(key(idempotencyId, REQUEST_FINGERPRINT))).isFalse();
    assertThat(
            idempotencyResultRedisTemplate.hasKey(
                resultKey(idempotencyId, REQUEST_FINGERPRINT)))
        .isFalse();
    assertThat(idempotencyResultRedisTemplate.hasKey(requestKey(idempotencyId, REQUEST_FINGERPRINT)))
        .isFalse();
  }

  private String key(final UUID idempotencyId, final String requestFingerprint) {
    return RedisIdempotencyNames.KEY_PREFIX_SYNCHRONOUS
        + idempotencyId
        + ":"
        + requestFingerprint;
  }

  private String resultKey(final UUID idempotencyId, final String requestFingerprint) {
    return key(idempotencyId, requestFingerprint) + RedisIdempotencyNames.KEY_SUFFIX_RESULT;
  }

  private String requestKey(final UUID idempotencyId, final String requestFingerprint) {
    return key(idempotencyId, requestFingerprint) + RedisIdempotencyNames.KEY_SUFFIX_REQUEST;
  }
}
