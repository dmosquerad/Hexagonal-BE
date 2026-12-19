package com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.domain.port.out.configuration.IdempotencyConfigurationPort;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencySynchronousRepositoryPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.idempotency.IdempotencySynchronousDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.idempotency.IdempotencySynchronousDao.IdempotencySynchronousValueDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.idempotency.IdempotencySynchronousRedisMapper;
import java.time.Duration;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Repository;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;

@Repository
@RequiredArgsConstructor
public class IdempotencySynchronousRepositoryRedisAdapterImpl
    implements IdempotencySynchronousRepositoryPort {
  private final IdempotencySynchronousRedisMapper mapper;
  private final StringRedisTemplate stringRedisTemplate;
  private final IdempotencyConfigurationPort idempotencyConfigurationPort;

  @Override
  public IdempotencyClaimStatus claim(final @NonNull IdempotencyRequest<?> requestSnapshot) {
    final IdempotencySynchronousDao<?, Void> dao =
        mapper.toProcessingIdempotencySynchronousDao(requestSnapshot);
    final String key = dao.getRedisKey();
    final String processing = dao.serializeValue();

    final Duration processingTtl =
        idempotencyConfigurationPort.getTtlConfiguration().processingTtl();
    final ValueOperations<String, String> values = stringRedisTemplate.opsForValue();
    final Boolean claimed = values.setIfAbsent(key, processing, processingTtl);
    if (claimed == null) {
      throw new IllegalStateException(IdempotencyRedisSupport.CLAIM_RESULT_MISSING_MESSAGE);
    }
    if (claimed) {
      return IdempotencyClaimStatus.CLAIMED;
    }

    final String existing = values.get(key);
    if (existing == null) {
      throw new IllegalStateException("Redis idempotency reservation no longer exists");
    }
    return storedStatus(existing);
  }

  @Override
  public <T> void complete(
      final @NonNull IdempotencyRequest<?> requestSnapshot, final @NonNull T result) {
    final IdempotencySynchronousDao<?, T> dao =
        mapper.toCompletedIdempotencySynchronousDao(requestSnapshot, result);
    stringRedisTemplate
        .opsForValue()
        .set(
            dao.getRedisKey(),
            dao.serializeValue(),
            idempotencyConfigurationPort.getTtlConfiguration().completedTtl());
  }

  @Override
  public <T> T getCompletedResult(
      final @NonNull IdempotencyRequest<?> requestSnapshot, final @NonNull Class<T> resultType) {
    final IdempotencySynchronousDao<?, Void> dao =
        mapper.toIdempotencySynchronousDao(requestSnapshot);
    final String stored = stringRedisTemplate.opsForValue().get(dao.getRedisKey());
    if (stored == null) {
      throw new IllegalStateException("Redis completed idempotency result is missing");
    }

    final IdempotencySynchronousValueDao<T> value;
    try {
      value = IdempotencySynchronousDao.deserializeValue(stored, resultType);
    } catch (final JacksonException failure) {
      throw new IllegalStateException("Could not deserialize completed idempotency result", failure);
    }
    if (value == null
        || value.status() != IdempotencyClaimStatus.COMPLETED
        || value.result() == null) {
      throw new IllegalStateException("Redis completed idempotency result is missing");
    }
    return value.result();
  }

  @Override
  public void release(final @NonNull IdempotencyRequest<?> requestSnapshot) {
    final IdempotencySynchronousDao<?, Void> dao =
        mapper.toIdempotencySynchronousDao(requestSnapshot);
    if (stringRedisTemplate.delete(dao.getRedisKey()) == null) {
      throw new IllegalStateException("Redis did not return an idempotency release result");
    }
  }

  private IdempotencyClaimStatus storedStatus(final String stored) {
    final IdempotencySynchronousValueDao<JsonNode> value;
    try {
      value = IdempotencySynchronousDao.deserializeValue(stored, JsonNode.class);
    } catch (final JacksonException failure) {
      throw new IllegalStateException(
          IdempotencyRedisSupport.UNKNOWN_IDEMPOTENCY_STATUS_MESSAGE, failure);
    }
    if (value == null
        || (value.status() != IdempotencyClaimStatus.PROCESSING
            && value.status() != IdempotencyClaimStatus.COMPLETED)) {
      throw new IllegalStateException(IdempotencyRedisSupport.UNKNOWN_IDEMPOTENCY_STATUS_MESSAGE);
    }
    return value.status();
  }
}
