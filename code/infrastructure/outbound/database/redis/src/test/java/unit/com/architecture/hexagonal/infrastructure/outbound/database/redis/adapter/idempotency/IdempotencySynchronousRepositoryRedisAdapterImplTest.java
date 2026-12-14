package com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.idempotency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyRequestTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.naming.RedisIdempotencyNames;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

@ExtendWith(MockitoExtension.class)
class IdempotencySynchronousRepositoryRedisAdapterImplTest {

  private static final UUID IDEMPOTENCY_ID =
      UUID.fromString("00000000-0000-0000-0000-000000000001");
  private static final Duration PROCESSING_TTL = Duration.ofSeconds(60);
  private static final Duration COMPLETED_TTL = Duration.ofHours(24);
  private static final Map<String, String> RESULT = Map.of("name", "Ada");
  private static final IdempotencyRequest REQUEST_SNAPSHOT =
      IdempotencyRequestTestDataBuilder.builder().build().idempotencyRequest();
  private static final String IDEMPOTENCY_KEY =
      RedisIdempotencyNames.KEY_PREFIX_SYNCHRONOUS
          + IDEMPOTENCY_ID
          + ":"
          + REQUEST_SNAPSHOT.fingerprint();
  private static final String RESULT_KEY =
      IDEMPOTENCY_KEY + RedisIdempotencyNames.KEY_SUFFIX_RESULT;
  private static final String REQUEST_KEY =
      IDEMPOTENCY_KEY + RedisIdempotencyNames.KEY_SUFFIX_REQUEST;

  @Mock private StringRedisTemplate stringRedisTemplate;
  @Mock private ValueOperations<String, String> valueOperations;
  @Mock private RedisTemplate<String, Object> idempotencyResultRedisTemplate;
  @Mock private ValueOperations<String, Object> resultValueOperations;

  private IdempotencySynchronousRepositoryRedisAdapterImpl redisAdapter;

  @BeforeEach
  void setUp() {
    redisAdapter =
        new IdempotencySynchronousRepositoryRedisAdapterImpl(
            stringRedisTemplate, idempotencyResultRedisTemplate);
  }

  @Test
  void saveRequestSnapshotShouldStoreSnapshotWithCompletedTtl() {
    when(idempotencyResultRedisTemplate.opsForValue()).thenReturn(resultValueOperations);

    redisAdapter.saveRequestSnapshot(IDEMPOTENCY_ID, REQUEST_SNAPSHOT);

    verify(resultValueOperations).set(REQUEST_KEY, REQUEST_SNAPSHOT, COMPLETED_TTL);
  }

  @Test
  void claimShouldUseRequestFingerprintAndProcessingTtl() {
    when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.setIfAbsent(
            IDEMPOTENCY_KEY, IdempotencyClaimStatus.PROCESSING.name(), PROCESSING_TTL))
        .thenReturn(true);

    assertThat(redisAdapter.claim(IDEMPOTENCY_ID, REQUEST_SNAPSHOT))
        .isEqualTo(IdempotencyClaimStatus.CLAIMED);
  }

  @Test
  void claimShouldReturnExistingStatusForMatchingRequest() {
    when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.get(IDEMPOTENCY_KEY)).thenReturn(IdempotencyClaimStatus.PROCESSING.name());

    assertThat(redisAdapter.claim(IDEMPOTENCY_ID, REQUEST_SNAPSHOT))
        .isEqualTo(IdempotencyClaimStatus.PROCESSING);
  }

  @Test
  void claimShouldSeparateDifferentRequestsInKeys() {
    final IdempotencyRequest otherRequest =
        IdempotencyRequestTestDataBuilder.builder()
            .name("Different User")
            .build()
            .idempotencyRequest();
    final String keyForDifferentFingerprint =
        RedisIdempotencyNames.KEY_PREFIX_SYNCHRONOUS
            + IDEMPOTENCY_ID
            + ":"
            + otherRequest.fingerprint();
    when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.get(keyForDifferentFingerprint))
        .thenReturn(IdempotencyClaimStatus.COMPLETED.name());

    assertThat(redisAdapter.claim(IDEMPOTENCY_ID, otherRequest))
        .isEqualTo(IdempotencyClaimStatus.COMPLETED);
    verify(valueOperations).get(keyForDifferentFingerprint);
  }

  @Test
  void claimShouldThrowWhenRedisDoesNotReturnClaimResult() {
    when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.setIfAbsent(
            IDEMPOTENCY_KEY, IdempotencyClaimStatus.PROCESSING.name(), PROCESSING_TTL))
        .thenReturn(null);

    assertThatThrownBy(() -> redisAdapter.claim(IDEMPOTENCY_ID, REQUEST_SNAPSHOT))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining(IdempotencyRedisSupport.CLAIM_RESULT_MISSING_MESSAGE);
  }

  @Test
  void claimShouldThrowWhenRedisContainsUnknownStatus() {
    when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.get(IDEMPOTENCY_KEY)).thenReturn("UNKNOWN");

    assertThatThrownBy(() -> redisAdapter.claim(IDEMPOTENCY_ID, REQUEST_SNAPSHOT))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining(IdempotencyRedisSupport.UNKNOWN_IDEMPOTENCY_STATUS_MESSAGE);
  }

  @Test
  void completeShouldStoreResultAndCompletedStatus() {
    when(idempotencyResultRedisTemplate.opsForValue()).thenReturn(resultValueOperations);
    when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);

    redisAdapter.complete(IDEMPOTENCY_ID, REQUEST_SNAPSHOT, RESULT);

    verify(resultValueOperations).set(RESULT_KEY, RESULT, COMPLETED_TTL);
    verify(valueOperations)
        .set(IDEMPOTENCY_KEY, IdempotencyClaimStatus.COMPLETED.name(), COMPLETED_TTL);
  }

  @Test
  void getCompletedResultShouldReturnStoredObject() {
    when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.get(IDEMPOTENCY_KEY)).thenReturn(IdempotencyClaimStatus.COMPLETED.name());
    when(idempotencyResultRedisTemplate.opsForValue()).thenReturn(resultValueOperations);
    when(resultValueOperations.get(RESULT_KEY)).thenReturn(RESULT);

    assertThat(redisAdapter.getCompletedResult(IDEMPOTENCY_ID, REQUEST_SNAPSHOT, Map.class))
        .isSameAs(RESULT);
  }

  @Test
  void getCompletedResultShouldFailWhenNoResultWasStored() {
    when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.get(IDEMPOTENCY_KEY)).thenReturn(IdempotencyClaimStatus.COMPLETED.name());
    when(idempotencyResultRedisTemplate.opsForValue()).thenReturn(resultValueOperations);
    when(resultValueOperations.get(RESULT_KEY)).thenReturn(null);

    assertThatThrownBy(
            () -> redisAdapter.getCompletedResult(IDEMPOTENCY_ID, REQUEST_SNAPSHOT, Map.class))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining(IdempotencyRedisSupport.COMPLETED_RESULT_MISSING_MESSAGE);
  }

  @Test
  void getCompletedResultShouldRejectUnexpectedStoredObjectType() {
    when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.get(IDEMPOTENCY_KEY)).thenReturn(IdempotencyClaimStatus.COMPLETED.name());
    when(idempotencyResultRedisTemplate.opsForValue()).thenReturn(resultValueOperations);
    when(resultValueOperations.get(RESULT_KEY)).thenReturn(RESULT);

    assertThatThrownBy(
            () -> redisAdapter.getCompletedResult(IDEMPOTENCY_ID, REQUEST_SNAPSHOT, String.class))
        .isInstanceOf(ClassCastException.class);
  }

  @Test
  void releaseShouldDeleteStatusAndResultKeys() {
    redisAdapter.release(IDEMPOTENCY_ID, REQUEST_SNAPSHOT);

    verify(stringRedisTemplate).delete(IDEMPOTENCY_KEY);
    verify(idempotencyResultRedisTemplate).delete(RESULT_KEY);
    verify(idempotencyResultRedisTemplate).delete(REQUEST_KEY);
  }
}
