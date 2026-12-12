package com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencyRepositoryWritePort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.naming.RedisIdempotencyNames;
import java.time.Duration;
import java.util.UUID;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class IdempotencyRepositoryWriteRedisAdapterImpl implements IdempotencyRepositoryWritePort {

  static final String CLAIM_RESULT_MISSING_MESSAGE =
      "Redis did not return an idempotency claim result";
  static final String UNKNOWN_IDEMPOTENCY_STATUS_MESSAGE =
      "Redis contains an unknown idempotency status";
  static final String COMPLETED_RESULT_MISSING_MESSAGE =
      "Redis does not contain a completed idempotency result";
  private static final Duration PROCESSING_TTL = Duration.ofSeconds(60);
  private static final Duration COMPLETED_TTL = Duration.ofHours(24);

  private final StringRedisTemplate stringRedisTemplate;
  private final RedisTemplate<String, Object> idempotencyResultRedisTemplate;

  @Override
  public IdempotencyClaimStatus claim(final @NonNull UUID idempotencyId) {
    final ValueOperations<String, String> valueOperations = stringRedisTemplate.opsForValue();
    final String key = key(idempotencyId);
    final Boolean claimed =
        valueOperations.setIfAbsent(key, IdempotencyClaimStatus.PROCESSING.name(), PROCESSING_TTL);
    if (claimed == null) {
      throw new IllegalStateException(CLAIM_RESULT_MISSING_MESSAGE);
    }
    if (claimed) {
      return IdempotencyClaimStatus.CLAIMED;
    }

    final String existingStatus = valueOperations.get(key);
    if (IdempotencyClaimStatus.PROCESSING.name().equals(existingStatus)) {
      return IdempotencyClaimStatus.PROCESSING;
    }
    if (IdempotencyClaimStatus.COMPLETED.name().equals(existingStatus)) {
      return IdempotencyClaimStatus.COMPLETED;
    }
    if (existingStatus == null) {
      return IdempotencyClaimStatus.PROCESSING;
    }
    throw new IllegalStateException(UNKNOWN_IDEMPOTENCY_STATUS_MESSAGE);
  }

  @Override
  public void complete(final @NonNull UUID idempotencyId) {
    idempotencyResultRedisTemplate.delete(resultKey(idempotencyId));
    stringRedisTemplate
        .opsForValue()
        .set(key(idempotencyId), IdempotencyClaimStatus.COMPLETED.name(), COMPLETED_TTL);
  }

  @Override
  public <T> void complete(final @NonNull UUID idempotencyId, final @NonNull T result) {
    idempotencyResultRedisTemplate
        .opsForValue()
        .set(resultKey(idempotencyId), result, COMPLETED_TTL);
    stringRedisTemplate
        .opsForValue()
        .set(key(idempotencyId), IdempotencyClaimStatus.COMPLETED.name(), COMPLETED_TTL);
  }

  @Override
  public <T> T getCompletedResult(
      final @NonNull UUID idempotencyId, final @NonNull Class<T> resultType) {
    final Object storedResult =
        idempotencyResultRedisTemplate.opsForValue().get(resultKey(idempotencyId));
    if (storedResult == null) {
      throw new IllegalStateException(COMPLETED_RESULT_MISSING_MESSAGE);
    }
    return resultType.cast(storedResult);
  }

  @Override
  public void release(final @NonNull UUID idempotencyId) {
    stringRedisTemplate.delete(key(idempotencyId));
    idempotencyResultRedisTemplate.delete(resultKey(idempotencyId));
  }

  private String key(final UUID idempotencyId) {
    return RedisIdempotencyNames.KEY_PREFIX_ASYNCHRONOUS + idempotencyId;
  }

  private String resultKey(final UUID idempotencyId) {
    return key(idempotencyId) + RedisIdempotencyNames.KEY_SUFFIX_RESULT;
  }
}
