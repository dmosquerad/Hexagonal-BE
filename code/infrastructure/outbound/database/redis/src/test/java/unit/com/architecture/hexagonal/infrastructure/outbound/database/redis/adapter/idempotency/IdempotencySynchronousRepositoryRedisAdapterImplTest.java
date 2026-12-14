package com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.idempotency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyRequestTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyTtlConfigurationVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.domain.port.out.configuration.IdempotencyConfigurationPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.naming.RedisIdempotencyNames;
import java.time.Duration;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

@ExtendWith(MockitoExtension.class)
class IdempotencySynchronousRepositoryRedisAdapterImplTest {

  private static final Duration PROCESSING_TTL = Duration.ofSeconds(60);
  private static final Duration COMPLETED_TTL = Duration.ofHours(24);
  private static final Map<String, String> RESULT = Map.of("name", "Ada");

  @Mock private StringRedisTemplate stringRedisTemplate;
  @Mock private ValueOperations<String, String> valueOperations;
  @Mock private RedisTemplate<String, Object> idempotencyResultRedisTemplate;
  @Mock private ValueOperations<String, Object> resultValueOperations;
  @Mock private IdempotencyConfigurationPort idempotencyConfigurationPort;

  @Test
  void saveRequestSnapshotShouldStoreSnapshotWithCompletedTtl() {
    final IdempotencySynchronousRepositoryRedisAdapterImpl redisAdapter =
        new IdempotencySynchronousRepositoryRedisAdapterImpl(
            stringRedisTemplate, idempotencyResultRedisTemplate, idempotencyConfigurationPort);
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.builder().build().idempotencyRequest();
    final String requestRedisKey = requestKey(requestSnapshot);
    when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
    when(idempotencyResultRedisTemplate.opsForValue()).thenReturn(resultValueOperations);

    redisAdapter.saveRequestSnapshot(requestSnapshot);

    verify(resultValueOperations).set(requestRedisKey, requestSnapshot, COMPLETED_TTL);
  }

  @Test
  void claimShouldUseRequestFingerprintAndProcessingTtl() {
    final IdempotencySynchronousRepositoryRedisAdapterImpl redisAdapter =
        new IdempotencySynchronousRepositoryRedisAdapterImpl(
            stringRedisTemplate, idempotencyResultRedisTemplate, idempotencyConfigurationPort);
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.builder().build().idempotencyRequest();
    final String idempotencyKey = idempotencyKey(requestSnapshot);
    when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
    when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.setIfAbsent(
            idempotencyKey, IdempotencyClaimStatus.PROCESSING.name(), PROCESSING_TTL))
        .thenReturn(true);

    assertThat(redisAdapter.claim(requestSnapshot)).isEqualTo(IdempotencyClaimStatus.CLAIMED);
  }

  @Test
  void claimShouldReturnExistingStatusForMatchingRequest() {
    final IdempotencySynchronousRepositoryRedisAdapterImpl redisAdapter =
        new IdempotencySynchronousRepositoryRedisAdapterImpl(
            stringRedisTemplate, idempotencyResultRedisTemplate, idempotencyConfigurationPort);
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.builder().build().idempotencyRequest();
    final String idempotencyKey = idempotencyKey(requestSnapshot);
    when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.get(idempotencyKey)).thenReturn(IdempotencyClaimStatus.PROCESSING.name());

    assertThat(redisAdapter.claim(requestSnapshot)).isEqualTo(IdempotencyClaimStatus.PROCESSING);
  }

  @Test
  void claimShouldSeparateDifferentRequestsInKeys() {
    final IdempotencySynchronousRepositoryRedisAdapterImpl redisAdapter =
        new IdempotencySynchronousRepositoryRedisAdapterImpl(
            stringRedisTemplate, idempotencyResultRedisTemplate, idempotencyConfigurationPort);
    final IdempotencyRequest otherRequest =
        IdempotencyRequestTestDataBuilder.builder()
            .name("Different User")
            .build()
            .idempotencyRequest();
    final String keyForDifferentFingerprint = idempotencyKey(otherRequest);
    when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.get(keyForDifferentFingerprint))
        .thenReturn(IdempotencyClaimStatus.COMPLETED.name());

    assertThat(redisAdapter.claim(otherRequest)).isEqualTo(IdempotencyClaimStatus.COMPLETED);
    verify(valueOperations).get(keyForDifferentFingerprint);
  }

  @Test
  void claimShouldThrowWhenRedisDoesNotReturnClaimResult() {
    final IdempotencySynchronousRepositoryRedisAdapterImpl redisAdapter =
        new IdempotencySynchronousRepositoryRedisAdapterImpl(
            stringRedisTemplate, idempotencyResultRedisTemplate, idempotencyConfigurationPort);
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.builder().build().idempotencyRequest();
    final String idempotencyKey = idempotencyKey(requestSnapshot);
    when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
    when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.setIfAbsent(
            idempotencyKey, IdempotencyClaimStatus.PROCESSING.name(), PROCESSING_TTL))
        .thenReturn(null);

    assertThatThrownBy(() -> redisAdapter.claim(requestSnapshot))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining(IdempotencyRedisSupport.CLAIM_RESULT_MISSING_MESSAGE);
  }

  @Test
  void claimShouldThrowWhenRedisContainsUnknownStatus() {
    final IdempotencySynchronousRepositoryRedisAdapterImpl redisAdapter =
        new IdempotencySynchronousRepositoryRedisAdapterImpl(
            stringRedisTemplate, idempotencyResultRedisTemplate, idempotencyConfigurationPort);
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.builder().build().idempotencyRequest();
    final String idempotencyKey = idempotencyKey(requestSnapshot);
    when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.get(idempotencyKey)).thenReturn("UNKNOWN");

    assertThatThrownBy(() -> redisAdapter.claim(requestSnapshot))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining(IdempotencyRedisSupport.UNKNOWN_IDEMPOTENCY_STATUS_MESSAGE);
  }

  @Test
  void completeShouldStoreResultAndCompletedStatus() {
    final IdempotencySynchronousRepositoryRedisAdapterImpl redisAdapter =
        new IdempotencySynchronousRepositoryRedisAdapterImpl(
            stringRedisTemplate, idempotencyResultRedisTemplate, idempotencyConfigurationPort);
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.builder().build().idempotencyRequest();
    final String idempotencyKey = idempotencyKey(requestSnapshot);
    final String resultRedisKey = resultKey(requestSnapshot);
    when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
    when(idempotencyResultRedisTemplate.opsForValue()).thenReturn(resultValueOperations);
    when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);

    redisAdapter.complete(requestSnapshot, RESULT);

    verify(resultValueOperations).set(resultRedisKey, RESULT, COMPLETED_TTL);
    verify(valueOperations)
        .set(idempotencyKey, IdempotencyClaimStatus.COMPLETED.name(), COMPLETED_TTL);
  }

  @Test
  void getCompletedResultShouldReturnStoredObject() {
    final IdempotencySynchronousRepositoryRedisAdapterImpl redisAdapter =
        new IdempotencySynchronousRepositoryRedisAdapterImpl(
            stringRedisTemplate, idempotencyResultRedisTemplate, idempotencyConfigurationPort);
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.builder().build().idempotencyRequest();
    final String idempotencyKey = idempotencyKey(requestSnapshot);
    final String resultRedisKey = resultKey(requestSnapshot);
    when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.get(idempotencyKey)).thenReturn(IdempotencyClaimStatus.COMPLETED.name());
    when(idempotencyResultRedisTemplate.opsForValue()).thenReturn(resultValueOperations);
    when(resultValueOperations.get(resultRedisKey)).thenReturn(RESULT);

    assertThat(redisAdapter.getCompletedResult(requestSnapshot, Map.class)).isSameAs(RESULT);
  }

  @Test
  void getCompletedResultShouldFailWhenNoResultWasStored() {
    final IdempotencySynchronousRepositoryRedisAdapterImpl redisAdapter =
        new IdempotencySynchronousRepositoryRedisAdapterImpl(
            stringRedisTemplate, idempotencyResultRedisTemplate, idempotencyConfigurationPort);
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.builder().build().idempotencyRequest();
    final String idempotencyKey = idempotencyKey(requestSnapshot);
    final String resultRedisKey = resultKey(requestSnapshot);
    when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.get(idempotencyKey)).thenReturn(IdempotencyClaimStatus.COMPLETED.name());
    when(idempotencyResultRedisTemplate.opsForValue()).thenReturn(resultValueOperations);
    when(resultValueOperations.get(resultRedisKey)).thenReturn(null);

    assertThatThrownBy(() -> redisAdapter.getCompletedResult(requestSnapshot, Map.class))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining(IdempotencyRedisSupport.COMPLETED_RESULT_MISSING_MESSAGE);
  }

  @Test
  void getCompletedResultShouldRejectUnexpectedStoredObjectType() {
    final IdempotencySynchronousRepositoryRedisAdapterImpl redisAdapter =
        new IdempotencySynchronousRepositoryRedisAdapterImpl(
            stringRedisTemplate, idempotencyResultRedisTemplate, idempotencyConfigurationPort);
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.builder().build().idempotencyRequest();
    final String idempotencyKey = idempotencyKey(requestSnapshot);
    final String resultRedisKey = resultKey(requestSnapshot);
    when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.get(idempotencyKey)).thenReturn(IdempotencyClaimStatus.COMPLETED.name());
    when(idempotencyResultRedisTemplate.opsForValue()).thenReturn(resultValueOperations);
    when(resultValueOperations.get(resultRedisKey)).thenReturn(RESULT);

    assertThatThrownBy(() -> redisAdapter.getCompletedResult(requestSnapshot, String.class))
        .isInstanceOf(ClassCastException.class);
  }

  @Test
  void releaseShouldDeleteStatusAndResultKeys() {
    final IdempotencySynchronousRepositoryRedisAdapterImpl redisAdapter =
        new IdempotencySynchronousRepositoryRedisAdapterImpl(
            stringRedisTemplate, idempotencyResultRedisTemplate, idempotencyConfigurationPort);
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.builder().build().idempotencyRequest();
    final String idempotencyKey = idempotencyKey(requestSnapshot);
    final String resultRedisKey = resultKey(requestSnapshot);
    final String requestRedisKey = requestKey(requestSnapshot);
    redisAdapter.release(requestSnapshot);

    verify(stringRedisTemplate).delete(idempotencyKey);
    verify(idempotencyResultRedisTemplate).delete(resultRedisKey);
    verify(idempotencyResultRedisTemplate).delete(requestRedisKey);
  }

  private String idempotencyKey(final IdempotencyRequest requestSnapshot) {
    return RedisIdempotencyNames.KEY_PREFIX_SYNCHRONOUS
        + requestSnapshot.idempotencyId()
        + ":"
        + requestSnapshot.fingerprint();
  }

  private String resultKey(final IdempotencyRequest requestSnapshot) {
    return idempotencyKey(requestSnapshot) + RedisIdempotencyNames.KEY_SUFFIX_RESULT;
  }

  private String requestKey(final IdempotencyRequest requestSnapshot) {
    return idempotencyKey(requestSnapshot) + RedisIdempotencyNames.KEY_SUFFIX_REQUEST;
  }
}
