package com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyTtlConfigurationVo;
import com.architecture.hexagonal.domain.port.out.configuration.IdempotencyConfigurationPort;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencySynchronousRepositoryPort;
import java.util.UUID;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class IdempotencySynchronousRepositoryRedisAdapterImpl
    implements IdempotencySynchronousRepositoryPort {

  private final StringRedisTemplate stringRedisTemplate;
  private final RedisTemplate<String, Object> idempotencyResultRedisTemplate;
  private final IdempotencyConfigurationPort idempotencyConfigurationPort;

  @Override
  public IdempotencyClaimStatus claim(final @NonNull IdempotencyRequest requestSnapshot) {
    final UUID idempotencyId = requestSnapshot.idempotencyId();
    final String requestFingerprint = requestSnapshot.fingerprint();
    final ValueOperations<String, String> valueOperations = stringRedisTemplate.opsForValue();
    final String key = IdempotencyRedisSupport.synchronousKey(idempotencyId, requestFingerprint);
    final String existingStatus = valueOperations.get(key);
    if (existingStatus != null) {
      return IdempotencyRedisSupport.parseStatus(existingStatus).status();
    }

    final String legacyStatus = valueOperations.get(IdempotencyRedisSupport.key(idempotencyId));
    if (legacyStatus != null) {
      final IdempotencyRedisSupport.StoredStatus storedLegacyStatus =
          IdempotencyRedisSupport.parseStatus(legacyStatus);
      if (requestFingerprint.equals(storedLegacyStatus.requestFingerprint())) {
        return storedLegacyStatus.status();
      }
    }

    final Boolean claimed =
        valueOperations.setIfAbsent(
            key,
            IdempotencyClaimStatus.PROCESSING.name(),
            idempotencyConfigurationPort.getTtlConfiguration().processingTtl());
    if (claimed == null) {
      throw new IllegalStateException(IdempotencyRedisSupport.CLAIM_RESULT_MISSING_MESSAGE);
    }
    if (claimed) {
      return IdempotencyClaimStatus.CLAIMED;
    }

    final String statusAfterClaim = valueOperations.get(key);
    if (statusAfterClaim == null) {
      return IdempotencyClaimStatus.PROCESSING;
    }

    return IdempotencyRedisSupport.parseStatus(statusAfterClaim).status();
  }

  @Override
  public void saveRequestSnapshot(final @NonNull IdempotencyRequest requestSnapshot) {
    final UUID idempotencyId = requestSnapshot.idempotencyId();
    final String requestFingerprint = requestSnapshot.fingerprint();
    final IdempotencyTtlConfigurationVo ttlConfiguration =
        idempotencyConfigurationPort.getTtlConfiguration();
    idempotencyResultRedisTemplate
        .opsForValue()
        .set(
            IdempotencyRedisSupport.synchronousRequestKey(idempotencyId, requestFingerprint),
            requestSnapshot,
            ttlConfiguration.completedTtl());
  }

  @Override
  public <T> void complete(
      final @NonNull IdempotencyRequest requestSnapshot, final @NonNull T result) {
    final UUID idempotencyId = requestSnapshot.idempotencyId();
    final String requestFingerprint = requestSnapshot.fingerprint();
    final IdempotencyTtlConfigurationVo ttlConfiguration =
        idempotencyConfigurationPort.getTtlConfiguration();
    idempotencyResultRedisTemplate
        .opsForValue()
        .set(
            IdempotencyRedisSupport.synchronousResultKey(idempotencyId, requestFingerprint),
            result,
            ttlConfiguration.completedTtl());
    stringRedisTemplate
        .opsForValue()
        .set(
            IdempotencyRedisSupport.synchronousKey(idempotencyId, requestFingerprint),
            IdempotencyClaimStatus.COMPLETED.name(),
            ttlConfiguration.completedTtl());
  }

  @Override
  public <T> T getCompletedResult(
      final @NonNull IdempotencyRequest requestSnapshot, final @NonNull Class<T> resultType) {
    final UUID idempotencyId = requestSnapshot.idempotencyId();
    final String requestFingerprint = requestSnapshot.fingerprint();
    final String synchronousKey =
        IdempotencyRedisSupport.synchronousKey(idempotencyId, requestFingerprint);
    final String synchronousStatus = stringRedisTemplate.opsForValue().get(synchronousKey);
    final String resultKey;
    if (synchronousStatus == null) {
      final String legacyStatus =
          stringRedisTemplate.opsForValue().get(IdempotencyRedisSupport.key(idempotencyId));
      if (legacyStatus == null) {
        throw new IllegalStateException(IdempotencyRedisSupport.COMPLETED_RESULT_MISSING_MESSAGE);
      }
      final IdempotencyRedisSupport.StoredStatus storedLegacyStatus =
          IdempotencyRedisSupport.parseStatus(legacyStatus);
      if (!IdempotencyClaimStatus.COMPLETED.equals(storedLegacyStatus.status())
          || !requestFingerprint.equals(storedLegacyStatus.requestFingerprint())) {
        throw new IllegalStateException(IdempotencyRedisSupport.COMPLETED_RESULT_MISSING_MESSAGE);
      }
      resultKey = IdempotencyRedisSupport.resultKey(idempotencyId);
    } else {
      resultKey = IdempotencyRedisSupport.synchronousResultKey(idempotencyId, requestFingerprint);
    }

    final Object storedResult = idempotencyResultRedisTemplate.opsForValue().get(resultKey);
    if (storedResult == null) {
      throw new IllegalStateException(IdempotencyRedisSupport.COMPLETED_RESULT_MISSING_MESSAGE);
    }
    return resultType.cast(storedResult);
  }

  @Override
  public void release(final @NonNull IdempotencyRequest requestSnapshot) {
    final UUID idempotencyId = requestSnapshot.idempotencyId();
    final String requestFingerprint = requestSnapshot.fingerprint();
    stringRedisTemplate.delete(
        IdempotencyRedisSupport.synchronousKey(idempotencyId, requestFingerprint));
    idempotencyResultRedisTemplate.delete(
        IdempotencyRedisSupport.synchronousResultKey(idempotencyId, requestFingerprint));
    idempotencyResultRedisTemplate.delete(
        IdempotencyRedisSupport.synchronousRequestKey(idempotencyId, requestFingerprint));
  }
}
