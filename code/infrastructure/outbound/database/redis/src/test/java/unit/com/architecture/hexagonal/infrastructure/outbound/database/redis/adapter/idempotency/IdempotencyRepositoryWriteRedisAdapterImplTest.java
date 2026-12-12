package com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.idempotency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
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
class IdempotencyRepositoryWriteRedisAdapterImplTest {

  static final UUID IDEMPOTENCY_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
  static final Duration PROCESSING_TTL = Duration.ofSeconds(60);
  static final Duration COMPLETED_TTL = Duration.ofHours(24);
  static final Map<String, String> RESULT = Map.of("name", "Ada");
  static final String IDEMPOTENCY_KEY =
      RedisIdempotencyNames.KEY_PREFIX_ASYNCHRONOUS + IDEMPOTENCY_ID;
  static final String RESULT_KEY = IDEMPOTENCY_KEY + RedisIdempotencyNames.KEY_SUFFIX_RESULT;

  @Mock StringRedisTemplate stringRedisTemplate;

  @Mock ValueOperations<String, String> valueOperations;

  @Mock RedisTemplate<String, Object> idempotencyResultRedisTemplate;

  @Mock ValueOperations<String, Object> resultValueOperations;

  IdempotencyRepositoryWriteRedisAdapterImpl redisAdapter;

  @BeforeEach
  void setUp() {
    redisAdapter =
        new IdempotencyRepositoryWriteRedisAdapterImpl(
            stringRedisTemplate, idempotencyResultRedisTemplate);
  }

  @Test
  void claimShouldUseProcessingTtl() {
    when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.setIfAbsent(
            IDEMPOTENCY_KEY, IdempotencyClaimStatus.PROCESSING.name(), PROCESSING_TTL))
        .thenReturn(true);

    assertThat(redisAdapter.claim(IDEMPOTENCY_ID)).isEqualTo(IdempotencyClaimStatus.CLAIMED);
  }

  @Test
  void claimShouldReturnProcessingWhenKeyIsAlreadyProcessing() {
    when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.setIfAbsent(
            IDEMPOTENCY_KEY, IdempotencyClaimStatus.PROCESSING.name(), PROCESSING_TTL))
        .thenReturn(false);
    when(valueOperations.get(IDEMPOTENCY_KEY)).thenReturn(IdempotencyClaimStatus.PROCESSING.name());

    assertThat(redisAdapter.claim(IDEMPOTENCY_ID)).isEqualTo(IdempotencyClaimStatus.PROCESSING);
  }

  @Test
  void claimShouldReturnCompletedWhenKeyIsAlreadyCompleted() {
    when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.setIfAbsent(
            IDEMPOTENCY_KEY, IdempotencyClaimStatus.PROCESSING.name(), PROCESSING_TTL))
        .thenReturn(false);
    when(valueOperations.get(IDEMPOTENCY_KEY)).thenReturn(IdempotencyClaimStatus.COMPLETED.name());

    assertThat(redisAdapter.claim(IDEMPOTENCY_ID)).isEqualTo(IdempotencyClaimStatus.COMPLETED);
  }

  @Test
  void claimShouldThrowWhenRedisDoesNotReturnClaimResult() {
    when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.setIfAbsent(
            IDEMPOTENCY_KEY, IdempotencyClaimStatus.PROCESSING.name(), PROCESSING_TTL))
        .thenReturn(null);

    assertThatThrownBy(() -> redisAdapter.claim(IDEMPOTENCY_ID))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining(
            IdempotencyRepositoryWriteRedisAdapterImpl.CLAIM_RESULT_MISSING_MESSAGE);
  }

  @Test
  void claimShouldThrowWhenRedisContainsUnknownStatus() {
    when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.setIfAbsent(
            IDEMPOTENCY_KEY, IdempotencyClaimStatus.PROCESSING.name(), PROCESSING_TTL))
        .thenReturn(false);
    when(valueOperations.get(IDEMPOTENCY_KEY)).thenReturn("UNKNOWN");

    assertThatThrownBy(() -> redisAdapter.claim(IDEMPOTENCY_ID))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining(
            IdempotencyRepositoryWriteRedisAdapterImpl.UNKNOWN_IDEMPOTENCY_STATUS_MESSAGE);
  }

  @Test
  void completeShouldUseCompletedTtl() {
    when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);

    redisAdapter.complete(IDEMPOTENCY_ID);

    verify(idempotencyResultRedisTemplate).delete(RESULT_KEY);
    verify(valueOperations)
        .set(IDEMPOTENCY_KEY, IdempotencyClaimStatus.COMPLETED.name(), COMPLETED_TTL);
  }

  @Test
  void completeWithResultShouldStoreObjectAndMarkKeyCompleted() {
    when(idempotencyResultRedisTemplate.opsForValue()).thenReturn(resultValueOperations);
    when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);

    redisAdapter.complete(IDEMPOTENCY_ID, RESULT);

    verify(resultValueOperations).set(RESULT_KEY, RESULT, COMPLETED_TTL);
    verify(valueOperations)
        .set(IDEMPOTENCY_KEY, IdempotencyClaimStatus.COMPLETED.name(), COMPLETED_TTL);
  }

  @Test
  void getCompletedResultShouldReturnStoredObject() {
    when(idempotencyResultRedisTemplate.opsForValue()).thenReturn(resultValueOperations);
    when(resultValueOperations.get(RESULT_KEY)).thenReturn(RESULT);

    assertThat(redisAdapter.getCompletedResult(IDEMPOTENCY_ID, Map.class)).isSameAs(RESULT);
  }

  @Test
  void getCompletedResultShouldFailWhenNoResultWasStored() {
    when(idempotencyResultRedisTemplate.opsForValue()).thenReturn(resultValueOperations);
    when(resultValueOperations.get(RESULT_KEY)).thenReturn(null);

    assertThatThrownBy(() -> redisAdapter.getCompletedResult(IDEMPOTENCY_ID, Map.class))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining(
            IdempotencyRepositoryWriteRedisAdapterImpl.COMPLETED_RESULT_MISSING_MESSAGE);
  }

  @Test
  void getCompletedResultShouldRejectAnUnexpectedStoredObjectType() {
    when(idempotencyResultRedisTemplate.opsForValue()).thenReturn(resultValueOperations);
    when(resultValueOperations.get(RESULT_KEY)).thenReturn(RESULT);

    assertThatThrownBy(() -> redisAdapter.getCompletedResult(IDEMPOTENCY_ID, String.class))
        .isInstanceOf(ClassCastException.class);
  }

  @Test
  void releaseShouldDeleteStatusAndResultKeys() {
    redisAdapter.release(IDEMPOTENCY_ID);

    verify(stringRedisTemplate).delete(IDEMPOTENCY_KEY);
    verify(idempotencyResultRedisTemplate).delete(RESULT_KEY);
  }
}
