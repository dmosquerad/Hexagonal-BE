package com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.idempotency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyTtlConfigurationVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.port.out.configuration.IdempotencyConfigurationPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.naming.RedisIdempotencyNames;
import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

@ExtendWith(MockitoExtension.class)
class IdempotencyAsynchronousRepositoryRedisAdapterImplTest {

  private static final Duration PROCESSING_TTL = Duration.ofSeconds(60);
  private static final Duration COMPLETED_TTL = Duration.ofHours(24);
  private static final String REQUEST_FINGERPRINT = "request-fingerprint";

  @Mock private StringRedisTemplate stringRedisTemplate;
  @Mock private ValueOperations<String, String> valueOperations;
  @Mock private RedisTemplate<String, Object> idempotencyResultRedisTemplate;
  @Mock private IdempotencyConfigurationPort idempotencyConfigurationPort;

  @Test
  void claimShouldUseProcessingTtl() {
    final IdempotencyAsynchronousRepositoryRedisAdapterImpl redisAdapter =
        new IdempotencyAsynchronousRepositoryRedisAdapterImpl(
            stringRedisTemplate, idempotencyResultRedisTemplate, idempotencyConfigurationPort);
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000071");
    final String idempotencyKey = RedisIdempotencyNames.KEY_PREFIX_ASYNCHRONOUS + idempotencyId;
    when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
    when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.setIfAbsent(
            idempotencyKey, IdempotencyClaimStatus.PROCESSING.name(), PROCESSING_TTL))
        .thenReturn(true);

    assertThat(redisAdapter.claim(idempotencyId)).isEqualTo(IdempotencyClaimStatus.CLAIMED);
  }

  @Test
  void claimShouldReadStatusWrittenBySynchronousOperation() {
    final IdempotencyAsynchronousRepositoryRedisAdapterImpl redisAdapter =
        new IdempotencyAsynchronousRepositoryRedisAdapterImpl(
            stringRedisTemplate, idempotencyResultRedisTemplate, idempotencyConfigurationPort);
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000072");
    final String idempotencyKey = RedisIdempotencyNames.KEY_PREFIX_ASYNCHRONOUS + idempotencyId;
    when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
    when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.setIfAbsent(
            idempotencyKey, IdempotencyClaimStatus.PROCESSING.name(), PROCESSING_TTL))
        .thenReturn(false);
    when(valueOperations.get(idempotencyKey))
        .thenReturn(IdempotencyClaimStatus.PROCESSING.name() + ":" + REQUEST_FINGERPRINT);

    assertThat(redisAdapter.claim(idempotencyId)).isEqualTo(IdempotencyClaimStatus.PROCESSING);
  }

  @Test
  void claimShouldThrowWhenRedisDoesNotReturnClaimResult() {
    final IdempotencyAsynchronousRepositoryRedisAdapterImpl redisAdapter =
        new IdempotencyAsynchronousRepositoryRedisAdapterImpl(
            stringRedisTemplate, idempotencyResultRedisTemplate, idempotencyConfigurationPort);
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000073");
    final String idempotencyKey = RedisIdempotencyNames.KEY_PREFIX_ASYNCHRONOUS + idempotencyId;
    when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
    when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.setIfAbsent(
            idempotencyKey, IdempotencyClaimStatus.PROCESSING.name(), PROCESSING_TTL))
        .thenReturn(null);

    assertThatThrownBy(() -> redisAdapter.claim(idempotencyId))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining(IdempotencyRedisSupport.CLAIM_RESULT_MISSING_MESSAGE);
  }

  @Test
  void claimShouldThrowWhenRedisContainsUnknownStatus() {
    final IdempotencyAsynchronousRepositoryRedisAdapterImpl redisAdapter =
        new IdempotencyAsynchronousRepositoryRedisAdapterImpl(
            stringRedisTemplate, idempotencyResultRedisTemplate, idempotencyConfigurationPort);
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000074");
    final String idempotencyKey = RedisIdempotencyNames.KEY_PREFIX_ASYNCHRONOUS + idempotencyId;
    when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
    when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.setIfAbsent(
            idempotencyKey, IdempotencyClaimStatus.PROCESSING.name(), PROCESSING_TTL))
        .thenReturn(false);
    when(valueOperations.get(idempotencyKey)).thenReturn("UNKNOWN");

    assertThatThrownBy(() -> redisAdapter.claim(idempotencyId))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining(IdempotencyRedisSupport.UNKNOWN_IDEMPOTENCY_STATUS_MESSAGE);
  }

  @Test
  void completeShouldDeleteOldResultAndMarkKeyCompleted() {
    final IdempotencyAsynchronousRepositoryRedisAdapterImpl redisAdapter =
        new IdempotencyAsynchronousRepositoryRedisAdapterImpl(
            stringRedisTemplate, idempotencyResultRedisTemplate, idempotencyConfigurationPort);
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000075");
    final String idempotencyKey = RedisIdempotencyNames.KEY_PREFIX_ASYNCHRONOUS + idempotencyId;
    final String resultKey = idempotencyKey + RedisIdempotencyNames.KEY_SUFFIX_RESULT;
    when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
    when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);

    redisAdapter.complete(idempotencyId);

    verify(idempotencyResultRedisTemplate).delete(resultKey);
    verify(valueOperations)
        .set(idempotencyKey, IdempotencyClaimStatus.COMPLETED.name(), COMPLETED_TTL);
  }

  @Test
  void releaseShouldDeleteStatusAndResultKeys() {
    final IdempotencyAsynchronousRepositoryRedisAdapterImpl redisAdapter =
        new IdempotencyAsynchronousRepositoryRedisAdapterImpl(
            stringRedisTemplate, idempotencyResultRedisTemplate, idempotencyConfigurationPort);
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000076");
    final String idempotencyKey = RedisIdempotencyNames.KEY_PREFIX_ASYNCHRONOUS + idempotencyId;
    final String resultKey = idempotencyKey + RedisIdempotencyNames.KEY_SUFFIX_RESULT;

    redisAdapter.release(idempotencyId);

    verify(stringRedisTemplate).delete(idempotencyKey);
    verify(idempotencyResultRedisTemplate).delete(resultKey);
  }
}
